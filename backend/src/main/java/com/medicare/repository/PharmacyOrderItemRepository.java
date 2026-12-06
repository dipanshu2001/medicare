package com.medicare.repository;

import com.medicare.entity.PharmacyOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PharmacyOrderItemRepository
        extends JpaRepository<PharmacyOrderItem, Long> {

    List<PharmacyOrderItem> findByPharmacyOrderId(Long orderId);

    List<PharmacyOrderItem> findByMedicineId(Long medicineId);
}