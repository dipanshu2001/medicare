package com.medicare.service.impl;

import com.medicare.dto.request.BookAppointmentRequest;
import com.medicare.dto.response.AppointmentResponse;
import com.medicare.entity.Appointment;
import com.medicare.entity.AppointmentSlot;
import com.medicare.entity.Doctor;
import com.medicare.entity.Patient;
import com.medicare.entity.User;
import com.medicare.enums.AppointmentStatus;
import com.medicare.enums.SlotStatus;
import com.medicare.repository.AppointmentRepository;
import com.medicare.repository.AppointmentSlotRepository;
import com.medicare.repository.DoctorRepository;
import com.medicare.repository.PatientRepository;
import com.medicare.repository.UserRepository;
import com.medicare.service.AppointmentService;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AppointmentSlotRepository slotRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentServiceImpl(
            AppointmentRepository appointmentRepository,
            AppointmentSlotRepository slotRepository,
            PatientRepository patientRepository,
            UserRepository userRepository,
            DoctorRepository doctorRepository) {

        this.appointmentRepository = appointmentRepository;
        this.slotRepository = slotRepository;
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
    }

    // Books an available slot for the authenticated patient.
    @Override
    @Transactional
    public AppointmentResponse bookAppointment(
            String patientEmail,
            BookAppointmentRequest request) {

        User user = userRepository.findByEmailIgnoreCase(patientEmail)
                .orElseThrow(() -> new EntityNotFoundException("User account not found"));

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new EntityNotFoundException("Patient profile not found"));

        // Lock the slot to prevent simultaneous bookings.
        AppointmentSlot slot = slotRepository
                .findByIdForUpdate(request.slotId())
                .orElseThrow(() -> new EntityNotFoundException("Appointment slot not found"));

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new IllegalArgumentException(
                    "This appointment slot is no longer available");
        }

        Doctor doctor = doctorRepository
                .findByIdAndUser_ActiveTrue(slot.getDoctor().getId())
                .orElseThrow(() -> new EntityNotFoundException("Doctor is unavailable"));

        if (!Boolean.TRUE.equals(doctor.getAcceptingAppointments())) {
            throw new IllegalArgumentException(
                    "Doctor is currently not accepting appointments");
        }

        LocalDate slotDate = slot.getSlotDate();
        LocalTime startTime = slot.getStartTime();

        if (slotDate.isBefore(LocalDate.now())
                || (slotDate.isEqual(LocalDate.now())
                        && !startTime.isAfter(LocalTime.now()))) {

            throw new IllegalArgumentException(
                    "Cannot book an appointment in the past");
        }

        // Additional protection against an existing active booking.
        boolean alreadyBooked = appointmentRepository
                .existsBySlot_IdAndStatus(
                        slot.getId(),
                        AppointmentStatus.BOOKED);

        if (alreadyBooked) {
            throw new IllegalArgumentException(
                    "This appointment slot has already been booked");
        }

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .slot(slot)
                .status(AppointmentStatus.BOOKED)
                .reason(request.reason())
                .build();

        Appointment savedAppointment = appointmentRepository.save(appointment);

        // Slot and appointment changes are committed together.
        slot.setStatus(SlotStatus.BOOKED);

        return mapToResponse(savedAppointment);
    }

    // Converts the appointment entity into a response DTO.
    private AppointmentResponse mapToResponse(Appointment appointment) {

        AppointmentSlot slot = appointment.getSlot();

        return new AppointmentResponse(
                appointment.getId(),
                appointment.getDoctor().getId(),
                appointment.getDoctor().getFullName(),
                slot.getSlotDate(),
                slot.getStartTime(),
                slot.getEndTime(),
                appointment.getStatus(),
                appointment.getReason(),
                appointment.getBookedAt());
    }

    // Retrieves appointment history belonging to the authenticated patient.
    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getMyAppointments(String patientEmail) {

        Patient patient = getPatientByEmail(patientEmail);

        return appointmentRepository
                .findByPatient_IdOrderByBookedAtDesc(patient.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Cancels a booked appointment and releases its slot.
    @Override
    @Transactional
    public AppointmentResponse cancelAppointment(
            String patientEmail,
            Long appointmentId) {

        Patient patient = getPatientByEmail(patientEmail);

        Appointment appointment = appointmentRepository
                .findByIdAndPatientIdForUpdate(
                        appointmentId,
                        patient.getId())
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found"));

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalArgumentException(
                    "Only booked appointments can be cancelled");
        }

        AppointmentSlot slot = slotRepository
                .findByIdForUpdate(appointment.getSlot().getId())
                .orElseThrow(() -> new EntityNotFoundException("Appointment slot not found"));

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledAt(LocalDateTime.now());

        slot.setStatus(SlotStatus.AVAILABLE);

        return mapToResponse(appointment);
    }

    // Reschedules a booked appointment to another available slot.
    @Override
    @Transactional
    public AppointmentResponse rescheduleAppointment(
            String patientEmail,
            Long appointmentId,
            Long newSlotId) {

        Patient patient = getPatientByEmail(patientEmail);

        Appointment appointment = appointmentRepository
                .findByIdAndPatientIdForUpdate(
                        appointmentId,
                        patient.getId())
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found"));

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalArgumentException(
                    "Only booked appointments can be rescheduled");
        }

        AppointmentSlot oldSlot = slotRepository
                .findByIdForUpdate(appointment.getSlot().getId())
                .orElseThrow(() -> new EntityNotFoundException("Current slot not found"));

        AppointmentSlot newSlot = slotRepository
                .findByIdForUpdate(newSlotId)
                .orElseThrow(() -> new EntityNotFoundException("New appointment slot not found"));

        if (oldSlot.getId().equals(newSlot.getId())) {
            throw new IllegalArgumentException(
                    "Please select a different appointment slot");
        }

        if (newSlot.getStatus() != SlotStatus.AVAILABLE) {
            throw new IllegalArgumentException(
                    "The selected appointment slot is unavailable");
        }

        Doctor newDoctor = doctorRepository
                .findByIdAndUser_ActiveTrue(newSlot.getDoctor().getId())
                .orElseThrow(() -> new EntityNotFoundException("Doctor is unavailable"));

        if (!Boolean.TRUE.equals(newDoctor.getAcceptingAppointments())) {
            throw new IllegalArgumentException(
                    "Doctor is currently not accepting appointments");
        }

        LocalDate newDate = newSlot.getSlotDate();

        if (newDate.isBefore(LocalDate.now())
                || (newDate.isEqual(LocalDate.now())
                        && !newSlot.getStartTime().isAfter(LocalTime.now()))) {

            throw new IllegalArgumentException(
                    "Cannot reschedule to a past appointment slot");
        }

        boolean alreadyBooked = appointmentRepository
                .existsBySlot_IdAndStatus(
                        newSlot.getId(),
                        AppointmentStatus.BOOKED);

        if (alreadyBooked) {
            throw new IllegalArgumentException(
                    "The selected slot already has an active appointment");
        }

        // Release the previous slot.
        oldSlot.setStatus(SlotStatus.AVAILABLE);

        // Reserve the new slot.
        newSlot.setStatus(SlotStatus.BOOKED);

        appointment.setSlot(newSlot);
        appointment.setDoctor(newDoctor);

        return mapToResponse(appointment);
    }

    // Finds the patient profile using the authenticated user's email.
    private Patient getPatientByEmail(String email) {

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new EntityNotFoundException("User account not found"));

        return patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new EntityNotFoundException("Patient profile not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getDoctorQueue(String doctorEmail, LocalDate date) {

        Doctor doctor = getDoctorByEmail(doctorEmail);

        return appointmentRepository.findDoctorQueue(
                doctor.getId(),
                date,
                AppointmentStatus.BOOKED)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public AppointmentResponse completeAppointment(String doctorEmail, Long appointmentId) {

        return updateDoctorAppointmentStatus(
                doctorEmail,
                appointmentId,
                AppointmentStatus.COMPLETED);
    }

    @Override
    @Transactional
    public AppointmentResponse markAppointmentNoShow(String doctorEmail, Long appointmentId) {

        return updateDoctorAppointmentStatus(
                doctorEmail,
                appointmentId,
                AppointmentStatus.NO_SHOW);
    }

    private AppointmentResponse updateDoctorAppointmentStatus(
            String doctorEmail,
            Long appointmentId,
            AppointmentStatus newStatus) {

        Doctor doctor = getDoctorByEmail(doctorEmail);

        Appointment appointment = appointmentRepository
                .findByIdAndDoctorIdForUpdate(appointmentId, doctor.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Appointment not found"));

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalArgumentException(
                    "Only booked appointments can be updated");
        }

        if (appointment.getSlot().getSlotDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Future appointments cannot be marked as completed or no-show");
        }

        appointment.setStatus(newStatus);

        return mapToResponse(appointment);
    }

    private Doctor getDoctorByEmail(String email) {

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User account not found"));

        return doctorRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Doctor profile not found"));
    }
}