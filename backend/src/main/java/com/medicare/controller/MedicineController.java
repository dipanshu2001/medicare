
package com.medicare.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.medicare.dto.request.CreateMedicineRequest;
import com.medicare.dto.request.UpdateMedicineRequest;
import com.medicare.dto.request.UpdateStockRequest;
import com.medicare.dto.response.MedicineResponse;
import com.medicare.service.MedicineService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/medicines")
public class MedicineController {

    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    // Create a new medicine.
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<MedicineResponse> createMedicine(
            @Valid @RequestBody CreateMedicineRequest request) {

        MedicineResponse response = medicineService.createMedicine(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all active medicines.
    @GetMapping
    public ResponseEntity<List<MedicineResponse>> getAllMedicines() {

        List<MedicineResponse> medicines = medicineService.getAllActiveMedicines();

        return ResponseEntity.ok(medicines);
    }

    // Get an active medicine by ID.
    @GetMapping("/{id}")
    public ResponseEntity<MedicineResponse> getMedicineById(
            @PathVariable Long id) {

        MedicineResponse response = medicineService.getMedicineById(id);

        return ResponseEntity.ok(response);
    }

    // Get medicines with stock below 10.
    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<MedicineResponse>> getLowStockMedicines() {

        List<MedicineResponse> medicines = medicineService.getLowStockMedicines();

        return ResponseEntity.ok(medicines);
    }

    // Update medicine details.
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<MedicineResponse> updateMedicine(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMedicineRequest request) {

        MedicineResponse response = medicineService.updateMedicine(id, request);

        return ResponseEntity.ok(response);
    }

    // Update medicine stock.
    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<MedicineResponse> updateStock(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStockRequest request) {

        MedicineResponse response = medicineService.updateStock(id, request);

        return ResponseEntity.ok(response);
    }
}
