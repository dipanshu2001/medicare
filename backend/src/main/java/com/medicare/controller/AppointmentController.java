package com.medicare.controller;

import com.medicare.dto.request.BookAppointmentRequest;
import com.medicare.dto.request.RescheduleAppointmentRequest;
import com.medicare.dto.response.AppointmentResponse;
import com.medicare.service.AppointmentService;

import jakarta.validation.Valid;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // Allows an authenticated patient to book an available appointment slot.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('PATIENT')")
    public AppointmentResponse bookAppointment(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody BookAppointmentRequest request) {

        return appointmentService.bookAppointment(
                userDetails.getUsername(), request);
    }

    // Retrieves appointment history of the authenticated patient.
    @GetMapping("/my")
    @PreAuthorize("hasRole('PATIENT')")
    public List<AppointmentResponse> getMyAppointments(
            @AuthenticationPrincipal UserDetails userDetails) {

        return appointmentService.getMyAppointments(
                userDetails.getUsername());
    }

    // Cancels an appointment belonging to the authenticated patient.
    @PatchMapping("/{appointmentId}/cancel")
    @PreAuthorize("hasRole('PATIENT')")
    public AppointmentResponse cancelAppointment(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long appointmentId) {

        return appointmentService.cancelAppointment(
                userDetails.getUsername(), appointmentId);
    }

    // Reschedules an appointment belonging to the authenticated patient.
    @PatchMapping("/{appointmentId}/reschedule")
    @PreAuthorize("hasRole('PATIENT')")
    public AppointmentResponse rescheduleAppointment(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long appointmentId,
            @Valid @RequestBody RescheduleAppointmentRequest request) {

        return appointmentService.rescheduleAppointment(
                userDetails.getUsername(),
                appointmentId,
                request.slotId());
    }

    // Retrieves today's appointment queue for the authenticated doctor.
    @GetMapping("/doctor/today")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<AppointmentResponse> getTodayQueue(
            @AuthenticationPrincipal UserDetails userDetails) {

        return appointmentService.getDoctorQueue(
                userDetails.getUsername(), LocalDate.now());
    }

    // Retrieves the authenticated doctor's queue for a selected date.
    @GetMapping("/doctor/queue")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<AppointmentResponse> getDoctorQueue(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam LocalDate date) {

        return appointmentService.getDoctorQueue(
                userDetails.getUsername(), date);
    }

    // Marks an appointment as completed by its assigned doctor.
    @PatchMapping("/{appointmentId}/complete")
    @PreAuthorize("hasRole('DOCTOR')")
    public AppointmentResponse completeAppointment(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long appointmentId) {

        return appointmentService.completeAppointment(
                userDetails.getUsername(), appointmentId);
    }

    // Marks an appointment as no-show by its assigned doctor.
    @PatchMapping("/{appointmentId}/no-show")
    @PreAuthorize("hasRole('DOCTOR')")
    public AppointmentResponse markAppointmentNoShow(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long appointmentId) {

        return appointmentService.markAppointmentNoShow(
                userDetails.getUsername(), appointmentId);
    }
}
