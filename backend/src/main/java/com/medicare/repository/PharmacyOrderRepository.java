package com.medicare.repository;

import com.medicare.entity.PharmacyOrder;
import com.medicare.enums.OrderStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PharmacyOrderRepository extends JpaRepository<PharmacyOrder, Long> {

    List<PharmacyOrder> findByPatientIdOrderByOrderedAtDesc(Long patientId);

    List<PharmacyOrder> findByStatusOrderByOrderedAtAsc(OrderStatus status);

    List<PharmacyOrder> findAllByOrderByOrderedAtDesc();

    // Locks an order while it is being updated to prevent concurrent status
    // changes.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PharmacyOrder> findWithLockingById(Long id);
}