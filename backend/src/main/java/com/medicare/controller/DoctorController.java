
package com.medicare.controller;

import com.medicare.dto.request.CreateDoctorRequest;
import com.medicare.dto.request.UpdateDoctorProfileRequest;
import com.medicare.dto.response.DoctorPageResponse;
import com.medicare.dto.response.DoctorResponse;
import com.medicare.service.DoctorService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    // Creates a doctor account. Only administrators can perform this action.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public DoctorResponse createDoctor(
            @Valid @RequestBody CreateDoctorRequest request) {

        return doctorService.createDoctor(request);
    }

    // Searches doctors using filters, sorting and pagination.
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public DoctorPageResponse searchDoctors(

            @RequestParam(required = false) String keyword,

            @RequestParam(required = false) String specialization,

            @RequestParam(required = false) BigDecimal minFee,

            @RequestParam(required = false) BigDecimal maxFee,

            @RequestParam(required = false) Integer minExperience,

            @RequestParam(required = false) BigDecimal minRating,

            @RequestParam(required = false) Boolean available,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "fullName") String sortBy,

            @RequestParam(defaultValue = "ASC") String sortDirection) {

        return doctorService.searchDoctors(
                keyword,
                specialization,
                minFee,
                maxFee,
                minExperience,
                minRating,
                available,
                page,
                size,
                sortBy,
                sortDirection
        );
    }

    // Returns a doctor's public profile.
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public DoctorResponse getDoctorById(
            @PathVariable Long id) {

        return doctorService.getDoctorById(id);
    }

    // Returns the authenticated doctor's own profile.
    @GetMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    public DoctorResponse getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        return doctorService.getMyProfile(userDetails.getUsername());
    }

    // Updates the authenticated doctor's own profile.
    @PutMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    public DoctorResponse updateMyProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody UpdateDoctorProfileRequest request) {

        return doctorService.updateMyProfile(
                userDetails.getUsername(),
                request
        );
    }
}
