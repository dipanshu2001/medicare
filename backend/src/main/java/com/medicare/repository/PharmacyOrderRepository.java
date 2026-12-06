package com.medicare.repository;

import com.medicare.entity.PharmacyOrder;
import com.medicare.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PharmacyOrderRepository extends JpaRepository<PharmacyOrder, Long> {

    List<PharmacyOrder> findByPatientIdOrderByOrderedAtDesc(Long patientId);

    List<PharmacyOrder> findByStatusOrderByOrderedAtAsc(OrderStatus status);

    List<PharmacyOrder> findAllByOrderByOrderedAtDesc();
}