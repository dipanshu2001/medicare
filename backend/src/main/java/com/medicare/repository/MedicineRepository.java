package com.medicare.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.medicare.entity.Medicine;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    List<Medicine> findByActiveTrue();

    List<Medicine> findByStockQuantityLessThanAndActiveTrue(Integer threshold);

    boolean existsByNameIgnoreCaseAndStrengthIgnoreCase(String name, String strength);

    Optional<Medicine> findByIdAndActiveTrue(Long id);

    boolean existsByNameIgnoreCaseAndStrengthIgnoreCaseAndIdNot(
        String name,
        String strength,
        Long id
    );
}
