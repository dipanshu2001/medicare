
package com.medicare.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.medicare.dto.request.CreateMedicineRequest;
import com.medicare.dto.request.UpdateMedicineRequest;
import com.medicare.dto.request.UpdateStockRequest;
import com.medicare.dto.response.MedicineResponse;
import com.medicare.entity.Medicine;
import com.medicare.repository.MedicineRepository;
import com.medicare.service.MedicineService;

import jakarta.persistence.EntityNotFoundException;

@Service
public class MedicineServiceImpl implements MedicineService {

    private static final int LOW_STOCK_THRESHOLD = 10;

    private final MedicineRepository medicineRepository;

    public MedicineServiceImpl(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    @Override
    @Transactional
    public MedicineResponse createMedicine(CreateMedicineRequest request) {

        boolean alreadyExists = medicineRepository
                .existsByNameIgnoreCaseAndStrengthIgnoreCase(
                        request.name(),
                        request.strength()
                );

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "Medicine with this name and strength already exists"
            );
        }

        Medicine medicine = Medicine.builder()
                .name(request.name())
                .strength(request.strength())
                .dosageForm(request.dosageForm())
                .unitPrice(request.unitPrice())
                .stockQuantity(request.stockQuantity())
                .expiryDate(request.expiryDate())
                .build();

        Medicine savedMedicine = medicineRepository.save(medicine);

        return mapToResponse(savedMedicine);
    }

    @Override
    @Transactional
    public MedicineResponse updateMedicine(Long id, UpdateMedicineRequest request) {

        Medicine medicine = medicineRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Active medicine not found with ID: " + id
                ));

        boolean alreadyExists = medicineRepository
                .existsByNameIgnoreCaseAndStrengthIgnoreCaseAndIdNot(
                        request.name(),
                        request.strength(),
                        id
                );

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "Another medicine with this name and strength already exists"
            );
        }

        medicine.setName(request.name());
        medicine.setStrength(request.strength());
        medicine.setDosageForm(request.dosageForm());
        medicine.setUnitPrice(request.unitPrice());
        medicine.setExpiryDate(request.expiryDate());

        Medicine updatedMedicine = medicineRepository.save(medicine);

        return mapToResponse(updatedMedicine);
    }

    @Override
    @Transactional
    public MedicineResponse updateStock(Long id, UpdateStockRequest request) {

        Medicine medicine = medicineRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Active medicine not found with ID: " + id
                ));

        medicine.setStockQuantity(request.stockQuantity());

        Medicine updatedMedicine = medicineRepository.save(medicine);

        return mapToResponse(updatedMedicine);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicineResponse> getAllActiveMedicines() {

        return medicineRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MedicineResponse getMedicineById(Long id) {

        Medicine medicine = medicineRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Active medicine not found with ID: " + id
                ));

        return mapToResponse(medicine);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicineResponse> getLowStockMedicines() {

        return medicineRepository
                .findByStockQuantityLessThanAndActiveTrue(LOW_STOCK_THRESHOLD)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private MedicineResponse mapToResponse(Medicine medicine) {

        return new MedicineResponse(
                medicine.getId(),
                medicine.getName(),
                medicine.getStrength(),
                medicine.getDosageForm(),
                medicine.getUnitPrice(),
                medicine.getStockQuantity(),
                medicine.getExpiryDate(),
                medicine.getActive(),
                medicine.getStockQuantity() < LOW_STOCK_THRESHOLD
        );
    }
}
