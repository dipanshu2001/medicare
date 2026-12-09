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
import java.time.LocalTime;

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
                .orElseThrow(() ->
                        new EntityNotFoundException("User account not found"));

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Patient profile not found"));

        // Lock the slot to prevent simultaneous bookings.
        AppointmentSlot slot = slotRepository
                .findByIdForUpdate(request.slotId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Appointment slot not found"));

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new IllegalArgumentException(
                    "This appointment slot is no longer available");
        }

        Doctor doctor = doctorRepository
                .findByIdAndUser_ActiveTrue(slot.getDoctor().getId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Doctor is unavailable"));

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
                        AppointmentStatus.BOOKED
                );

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

        Appointment savedAppointment =
                appointmentRepository.save(appointment);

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
                appointment.getBookedAt()
        );
    }
}