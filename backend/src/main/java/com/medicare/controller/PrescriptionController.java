package com.medicare.controller;

import com.medicare.dto.request.CreatePrescriptionRequest;
import com.medicare.dto.response.PrescriptionResponse;
import com.medicare.service.PrescriptionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    // Allows a doctor to prescribe medicines for a completed appointment.
    @PostMapping("/appointments/{appointmentId}")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('DOCTOR')")
    public PrescriptionResponse createPrescription(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long appointmentId,
            @Valid @RequestBody CreatePrescriptionRequest request) {

        return prescriptionService.createPrescription(
                userDetails.getUsername(),
                appointmentId,
                request);
    }

    // Retrieves prescriptions belonging to the authenticated patient.
    @GetMapping("/my")
    @PreAuthorize("hasRole('PATIENT')")
    public List<PrescriptionResponse> getMyPrescriptions(
            @AuthenticationPrincipal UserDetails userDetails) {

        return prescriptionService.getMyPrescriptions(
                userDetails.getUsername());
    }

    // Retrieves a prescription for its owning patient or assigned doctor.
    @GetMapping("/{prescriptionId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR')")
    public PrescriptionResponse getPrescriptionById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long prescriptionId) {

        return prescriptionService.getPrescriptionById(
                userDetails.getUsername(),
                prescriptionId);
    }

    // Retrieves prescriptions written by the authenticated doctor.
    @GetMapping("/doctor")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<PrescriptionResponse> getDoctorPrescriptions(
            @AuthenticationPrincipal UserDetails userDetails) {

        return prescriptionService.getDoctorPrescriptions(
                userDetails.getUsername());
    }

    @PutMapping("/{prescriptionId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<PrescriptionResponse> updatePrescription(
            @PathVariable Long prescriptionId,
            @Valid @RequestBody CreatePrescriptionRequest request,
            Principal principal) {

        PrescriptionResponse response = prescriptionService.updatePrescription(
                principal.getName(),
                prescriptionId,
                request);

        return ResponseEntity.ok(response);
    }
}
