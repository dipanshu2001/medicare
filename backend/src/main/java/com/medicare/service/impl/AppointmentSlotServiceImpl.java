package com.medicare.service.impl;

import com.medicare.dto.request.CreateAppointmentSlotRequest;
import com.medicare.dto.response.AppointmentSlotResponse;
import com.medicare.entity.AppointmentSlot;
import com.medicare.entity.Doctor;
import com.medicare.entity.User;
import com.medicare.enums.SlotStatus;
import com.medicare.repository.AppointmentSlotRepository;
import com.medicare.repository.DoctorRepository;
import com.medicare.repository.UserRepository;
import com.medicare.service.AppointmentSlotService;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentSlotServiceImpl implements AppointmentSlotService {

    private final AppointmentSlotRepository slotRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public AppointmentSlotServiceImpl(
            AppointmentSlotRepository slotRepository,
            DoctorRepository doctorRepository,
            UserRepository userRepository) {
        this.slotRepository = slotRepository;
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    // Creates an availability slot for the authenticated doctor.
    @Override
    @Transactional
    public AppointmentSlotResponse createSlot(
            String doctorEmail,
            CreateAppointmentSlotRequest request) {

        User user = userRepository.findByEmailIgnoreCase(doctorEmail)
                .orElseThrow(() -> new EntityNotFoundException("User account not found"));

        Doctor doctor = doctorRepository
                .findActiveByUserIdForUpdate(user.getId())
                .orElseThrow(() -> new EntityNotFoundException("Doctor profile not found"));

        if (!Boolean.TRUE.equals(doctor.getAcceptingAppointments())) {
            throw new IllegalArgumentException(
                    "You are currently not accepting appointments");
        }

        LocalDate slotDate = request.slotDate();
        LocalTime startTime = request.startTime();
        LocalTime endTime = request.endTime();

        if (slotDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Cannot create a slot for a past date");
        }

        if (slotDate.isEqual(LocalDate.now())
                && !startTime.isAfter(LocalTime.now())) {
            throw new IllegalArgumentException(
                    "Slot start time must be in the future");
        }

        boolean overlappingSlot = slotRepository.existsOverlappingSlot(
                doctor.getId(),
                slotDate,
                startTime,
                endTime);

        if (overlappingSlot) {
            throw new IllegalArgumentException(
                    "This slot overlaps with an existing slot");
        }

        AppointmentSlot slot = AppointmentSlot.builder()
                .doctor(doctor)
                .slotDate(slotDate)
                .startTime(startTime)
                .endTime(endTime)
                .status(SlotStatus.AVAILABLE)
                .build();

        AppointmentSlot savedSlot = slotRepository.save(slot);

        return mapToResponse(savedSlot);
    }

    // Converts a slot entity into its response representation.
    private AppointmentSlotResponse mapToResponse(AppointmentSlot slot) {

        return new AppointmentSlotResponse(
                slot.getId(),
                slot.getDoctor().getId(),
                slot.getSlotDate(),
                slot.getStartTime(),
                slot.getEndTime(),
                slot.getStatus());
    }

    // Retrieves all availability slots belonging to the authenticated doctor.
    @Override
    @Transactional(readOnly = true)
    public List<AppointmentSlotResponse> getMySlots(
            String doctorEmail,
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date");
        }

        User user = userRepository.findByEmailIgnoreCase(doctorEmail)
                .orElseThrow(() -> new EntityNotFoundException("User account not found"));

        Doctor doctor = doctorRepository
                .findByUser_IdAndUser_ActiveTrue(user.getId())
                .orElseThrow(() -> new EntityNotFoundException("Doctor profile not found"));

        return slotRepository
                .findByDoctor_IdAndSlotDateBetweenOrderBySlotDateAscStartTimeAsc(
                        doctor.getId(),
                        startDate,
                        endDate)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Retrieves future available slots for an active doctor.
    @Override
    @Transactional(readOnly = true)
    public List<AppointmentSlotResponse> getAvailableSlots(
            Long doctorId,
            LocalDate date) {

        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Cannot view available slots for a past date");
        }

        Doctor doctor = doctorRepository
                .findByIdAndUser_ActiveTrue(doctorId)
                .orElseThrow(() -> new EntityNotFoundException("Doctor not found"));

        if (!Boolean.TRUE.equals(doctor.getAcceptingAppointments())) {
            throw new IllegalArgumentException(
                    "Doctor is currently not accepting appointments");
        }

        return slotRepository
                .findByDoctor_IdAndSlotDateAndStatusOrderByStartTimeAsc(
                        doctorId,
                        date,
                        SlotStatus.AVAILABLE)
                .stream()
                .filter(slot -> !date.isEqual(LocalDate.now())
                        || slot.getStartTime().isAfter(LocalTime.now()))
                .map(this::mapToResponse)
                .toList();
    }
}
