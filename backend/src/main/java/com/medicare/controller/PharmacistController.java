
package com.medicare.controller;

import com.medicare.dto.request.CreatePharmacistRequest;
import com.medicare.dto.response.PharmacistResponse;
import com.medicare.service.PharmacistService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pharmacists")
public class PharmacistController {

    private final PharmacistService pharmacistService;

    public PharmacistController(PharmacistService pharmacistService) {
        this.pharmacistService = pharmacistService;
    }

    // Creates a pharmacist account. Only administrators can perform this action.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public PharmacistResponse createPharmacist(
            @Valid @RequestBody CreatePharmacistRequest request) {

        return pharmacistService.createPharmacist(request);
    }
}
