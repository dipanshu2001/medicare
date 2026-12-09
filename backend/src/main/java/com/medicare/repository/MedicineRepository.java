package com.medicare.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import com.medicare.entity.Medicine;

import jakarta.persistence.LockModeType;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    List<Medicine> findByActiveTrue();

    List<Medicine> findByStockQuantityLessThanAndActiveTrue(Integer threshold);

    boolean existsByNameIgnoreCaseAndStrengthIgnoreCase(String name, String strength);

    Optional<Medicine> findByIdAndActiveTrue(Long id);

    boolean existsByNameIgnoreCaseAndStrengthIgnoreCaseAndIdNot(
            String name,
            String strength,
            Long id);

    // Locks the medicine row during order processing to prevent concurrent orders
    // from overselling the available stock.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Medicine> findWithLockingByIdAndActiveTrue(Long id);

    // Locks a medicine row regardless of its active status for stock restoration.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Medicine> findWithLockingById(Long id);
}
