package com.medicare.service;

import java.util.List;

import com.medicare.dto.request.CreateMedicineRequest;
import com.medicare.dto.request.UpdateMedicineRequest;
import com.medicare.dto.request.UpdateStockRequest;
import com.medicare.dto.response.MedicineResponse;

public interface MedicineService {

    MedicineResponse createMedicine(CreateMedicineRequest request);

    List<MedicineResponse> getAllActiveMedicines();

    MedicineResponse getMedicineById(Long id);

    List<MedicineResponse> getLowStockMedicines();

    MedicineResponse updateMedicine(Long id, UpdateMedicineRequest request);

    MedicineResponse updateStock(Long id, UpdateStockRequest request);
}
