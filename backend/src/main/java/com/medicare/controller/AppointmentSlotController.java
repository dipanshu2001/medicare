
package com.medicare.controller;

import com.medicare.dto.request.CreateAppointmentSlotRequest;
import com.medicare.dto.response.AppointmentSlotResponse;
import com.medicare.service.AppointmentSlotService;

import jakarta.validation.Valid;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/appointments/slots")
public class AppointmentSlotController {

    private final AppointmentSlotService slotService;

    public AppointmentSlotController(AppointmentSlotService slotService) {
        this.slotService = slotService;
    }

    // Allows an authenticated doctor to create their own availability slot.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('DOCTOR')")
    public AppointmentSlotResponse createSlot(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateAppointmentSlotRequest request) {

        return slotService.createSlot(
                userDetails.getUsername(),
                request);
    }

    // Allows a doctor to view their own availability slots within a date range.
    @GetMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public List<AppointmentSlotResponse> getMySlots(
            @AuthenticationPrincipal UserDetails userDetails,

            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        return slotService.getMySlots(
                userDetails.getUsername(),
                startDate,
                endDate);
    }

    // Allows patients to view available slots for a selected doctor and date.
    @GetMapping("/available")
    @PreAuthorize("hasRole('PATIENT')")
    public List<AppointmentSlotResponse> getAvailableSlots(
            @RequestParam Long doctorId,

            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        return slotService.getAvailableSlots(doctorId, date);
    }
}
