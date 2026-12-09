package com.medicare.service.impl;

import com.medicare.dto.request.CreatePrescriptionRequest;
import com.medicare.dto.request.PrescriptionItemRequest;
import com.medicare.dto.response.PrescriptionItemResponse;
import com.medicare.dto.response.PrescriptionResponse;
import com.medicare.entity.Appointment;
import com.medicare.entity.Doctor;
import com.medicare.entity.Medicine;
import com.medicare.entity.Patient;
import com.medicare.entity.Prescription;
import com.medicare.entity.PrescriptionItem;
import com.medicare.entity.User;
import com.medicare.enums.AppointmentStatus;
import com.medicare.enums.Role;
import com.medicare.repository.AppointmentRepository;
import com.medicare.repository.DoctorRepository;
import com.medicare.repository.MedicineRepository;
import com.medicare.repository.PatientRepository;
import com.medicare.repository.PrescriptionRepository;
import com.medicare.repository.UserRepository;
import com.medicare.service.PrescriptionService;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public PrescriptionServiceImpl(
            PrescriptionRepository prescriptionRepository,
            AppointmentRepository appointmentRepository,
            MedicineRepository medicineRepository,
            UserRepository userRepository,
            DoctorRepository doctorRepository,
            PatientRepository patientRepository) {

        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
        this.medicineRepository = medicineRepository;
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    @Override
    @Transactional
    public PrescriptionResponse createPrescription(
            String doctorEmail,
            Long appointmentId,
            CreatePrescriptionRequest request) {

        User doctorUser = getUserByEmail(doctorEmail);

        Doctor doctor = doctorRepository
                .findByUser_IdAndUser_ActiveTrue(doctorUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Doctor profile not found"));

        Appointment appointment = appointmentRepository
                .findByIdAndDoctorIdForUpdate(appointmentId, doctor.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Appointment not found for this doctor"));

        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new IllegalArgumentException(
                    "Prescription can only be created for a completed appointment");
        }

        if (prescriptionRepository.existsByAppointment_Id(appointmentId)) {
            throw new IllegalArgumentException(
                    "A prescription already exists for this appointment");
        }

        if (request.followUpDate() != null
                && request.followUpDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Follow-up date cannot be in the past");
        }

        Prescription prescription = Prescription.builder()
                .appointment(appointment)
                .diagnosis(request.diagnosis().trim())
                .advice(request.advice())
                .followUpDate(request.followUpDate())
                .build();

        for (PrescriptionItemRequest itemRequest : request.items()) {

            Medicine medicine = medicineRepository
                    .findByIdAndActiveTrue(itemRequest.medicineId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Active medicine not found: "
                                    + itemRequest.medicineId()));

            if (medicine.getExpiryDate() != null
                    && medicine.getExpiryDate().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Expired medicine cannot be prescribed: "
                                + medicine.getName());
            }

            PrescriptionItem item = PrescriptionItem.builder()
                    .prescription(prescription)
                    .medicine(medicine)
                    .medicineName(medicine.getName())
                    .prescribedStrength(medicine.getStrength())
                    .dosage(itemRequest.dosage().trim())
                    .frequency(itemRequest.frequency().trim())
                    .durationDays(itemRequest.durationDays())
                    .instructions(itemRequest.instructions())
                    .build();

            prescription.getItems().add(item);
        }

        Prescription savedPrescription = prescriptionRepository.save(prescription);

        return mapToResponse(savedPrescription);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getMyPrescriptions(
            String patientEmail) {

        User patientUser = getUserByEmail(patientEmail);

        Patient patient = patientRepository.findByUserId(patientUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Patient profile not found"));

        return prescriptionRepository
                .findByAppointment_Patient_IdOrderByPrescribedAtDesc(
                        patient.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PrescriptionResponse getPrescriptionById(
            String userEmail,
            Long prescriptionId) {

        User user = getUserByEmail(userEmail);

        Prescription prescription = prescriptionRepository
                .findById(prescriptionId)
                .orElseThrow(() -> new EntityNotFoundException("Prescription not found"));

        if (user.getRole() == Role.PATIENT) {

            Patient patient = patientRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Patient profile not found"));

            if (!prescription.getAppointment().getPatient().getId()
                    .equals(patient.getId())) {
                throw new EntityNotFoundException("Prescription not found");
            }

        } else if (user.getRole() == Role.DOCTOR) {

            Doctor doctor = doctorRepository
                    .findByUser_IdAndUser_ActiveTrue(user.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Doctor profile not found"));

            if (!prescription.getAppointment().getDoctor().getId()
                    .equals(doctor.getId())) {
                throw new EntityNotFoundException("Prescription not found");
            }

        } else {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not allowed to access this prescription");
        }

        return mapToResponse(prescription);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getDoctorPrescriptions(
            String doctorEmail) {

        User doctorUser = getUserByEmail(doctorEmail);

        Doctor doctor = doctorRepository
                .findByUser_IdAndUser_ActiveTrue(doctorUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Doctor profile not found"));

        return prescriptionRepository
                .findByAppointment_Doctor_IdOrderByPrescribedAtDesc(
                        doctor.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new EntityNotFoundException("User account not found"));
    }

    private PrescriptionResponse mapToResponse(Prescription prescription) {

        Appointment appointment = prescription.getAppointment();

        List<PrescriptionItemResponse> items = prescription.getItems().stream()
                .map(item -> new PrescriptionItemResponse(
                        item.getMedicine().getId(),
                        item.getMedicineName(),
                        item.getPrescribedStrength(),
                        item.getDosage(),
                        item.getFrequency(),
                        item.getDurationDays(),
                        item.getInstructions()))
                .toList();

        return new PrescriptionResponse(
                prescription.getId(),
                appointment.getId(),
                appointment.getPatient().getId(),
                appointment.getPatient().getFullName(),
                appointment.getDoctor().getId(),
                appointment.getDoctor().getFullName(),
                prescription.getDiagnosis(),
                prescription.getAdvice(),
                prescription.getFollowUpDate(),
                prescription.getPrescribedAt(),
                items);
    }

    @Override
    @Transactional
    public PrescriptionResponse updatePrescription(
            String doctorEmail,
            Long prescriptionId,
            CreatePrescriptionRequest request) {

        User doctorUser = getUserByEmail(doctorEmail);

        Doctor doctor = doctorRepository
                .findByUser_IdAndUser_ActiveTrue(doctorUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Doctor profile not found"));

        // Find the prescription to identify its associated appointment.
        Prescription existingPrescription = prescriptionRepository
                .findById(prescriptionId)
                .orElseThrow(() -> new EntityNotFoundException("Prescription not found"));

        Long appointmentId = existingPrescription.getAppointment().getId();

        // Lock the appointment and verify that it belongs to this doctor.
        Appointment appointment = appointmentRepository
                .findByIdAndDoctorIdForUpdate(appointmentId, doctor.getId())
                .orElseThrow(() -> new EntityNotFoundException("Prescription not found"));

        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new IllegalArgumentException(
                    "Only prescriptions for completed appointments can be edited");
        }

        if (request.followUpDate() != null
                && request.followUpDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Follow-up date cannot be in the past");
        }

        // Update prescription details.
        existingPrescription.setDiagnosis(request.diagnosis().trim());
        existingPrescription.setAdvice(request.advice());
        existingPrescription.setFollowUpDate(request.followUpDate());

        // Replace the existing medicine list.
        // orphanRemoval deletes the previous prescription items.
        existingPrescription.getItems().clear();

        for (PrescriptionItemRequest itemRequest : request.items()) {

            Medicine medicine = medicineRepository
                    .findByIdAndActiveTrue(itemRequest.medicineId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Active medicine not found: "
                                    + itemRequest.medicineId()));

            if (medicine.getExpiryDate() != null
                    && medicine.getExpiryDate().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Expired medicine cannot be prescribed: "
                                + medicine.getName());
            }

            PrescriptionItem item = PrescriptionItem.builder()
                    .prescription(existingPrescription)
                    .medicine(medicine)
                    .medicineName(medicine.getName())
                    .prescribedStrength(medicine.getStrength())
                    .dosage(itemRequest.dosage().trim())
                    .frequency(itemRequest.frequency().trim())
                    .durationDays(itemRequest.durationDays())
                    .instructions(itemRequest.instructions())
                    .build();

            existingPrescription.getItems().add(item);
        }

        Prescription updatedPrescription = prescriptionRepository.save(existingPrescription);

        return mapToResponse(updatedPrescription);
    }

}
