
package com.medicare.repository;

import com.medicare.entity.AppointmentSlot;
import com.medicare.enums.SlotStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentSlotRepository
        extends JpaRepository<AppointmentSlot, Long> {

    // Retrieves all slots belonging to a doctor within a date range.
    List<AppointmentSlot> findByDoctor_IdAndSlotDateBetweenOrderBySlotDateAscStartTimeAsc(
            Long doctorId,
            LocalDate startDate,
            LocalDate endDate
    );

    // Retrieves slots for a doctor on a particular date and with a given status.
    List<AppointmentSlot> findByDoctor_IdAndSlotDateAndStatusOrderByStartTimeAsc(
            Long doctorId,
            LocalDate slotDate,
            SlotStatus status
    );

    // Checks whether a new slot overlaps an existing slot for the same doctor.
    @Query("""
            SELECT COUNT(s) > 0
            FROM AppointmentSlot s
            WHERE s.doctor.id = :doctorId
            AND s.slotDate = :slotDate
            AND s.startTime < :endTime
            AND s.endTime > :startTime
            """)
    boolean existsOverlappingSlot(
            @Param("doctorId") Long doctorId,
            @Param("slotDate") LocalDate slotDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );
    // Locks a slot while a booking or cancellation transaction is in progress.
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT s FROM AppointmentSlot s WHERE s.id = :slotId")
Optional<AppointmentSlot> findByIdForUpdate(
        @Param("slotId") Long slotId
);
}
