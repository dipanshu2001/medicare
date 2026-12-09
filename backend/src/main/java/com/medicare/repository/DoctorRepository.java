package com.medicare.repository;

import com.medicare.entity.Doctor;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByIdAndUser_ActiveTrue(Long id);

    Optional<Doctor> findByUser_IdAndUser_ActiveTrue(Long userId);

    // Locks the doctor's row while availability slots are being created.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT d FROM Doctor d
            JOIN d.user u
            WHERE u.id = :userId
            AND u.active = true
            """)
    Optional<Doctor> findActiveByUserIdForUpdate(
            @Param("userId") Long userId);

    // Searches active doctors using optional filters.
    @Query("""
            SELECT d FROM Doctor d
            JOIN d.user u
            WHERE u.active = true
            AND (
                :keyword IS NULL
                OR LOWER(d.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(d.specialization) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(d.bio) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            AND (
                :specialization IS NULL
                OR LOWER(d.specialization) = LOWER(:specialization)
            )
            AND (:minFee IS NULL OR d.consultationFee >= :minFee)
            AND (:maxFee IS NULL OR d.consultationFee <= :maxFee)
            AND (:minExperience IS NULL OR d.experienceYears >= :minExperience)
            AND (:minRating IS NULL OR d.averageRating >= :minRating)
            AND (
                :available IS NULL
                OR d.acceptingAppointments = :available
            )
            """)
    Page<Doctor> searchDoctors(
            @Param("keyword") String keyword,
            @Param("specialization") String specialization,
            @Param("minFee") BigDecimal minFee,
            @Param("maxFee") BigDecimal maxFee,
            @Param("minExperience") Integer minExperience,
            @Param("minRating") BigDecimal minRating,
            @Param("available") Boolean available,
            Pageable pageable);

    Optional<Doctor> findByUser_Id(Long userId);
}
