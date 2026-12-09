package com.medicare.repository;

import com.medicare.entity.Appointment;
import com.medicare.enums.AppointmentStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository
        extends JpaRepository<Appointment, Long> {

    // Checks whether a slot already has an active booking.
    boolean existsBySlot_IdAndStatus(
            Long slotId,
            AppointmentStatus status);

    // Retrieves a patient's appointment history.
    List<Appointment> findByPatient_IdOrderByBookedAtDesc(Long patientId);

    // Retrieves appointments belonging to a doctor on a particular date.
    @Query("""
            SELECT a FROM Appointment a
            WHERE a.doctor.id = :doctorId
            AND a.slot.slotDate = :appointmentDate
            ORDER BY a.slot.startTime ASC
            """)
    List<Appointment> findDoctorAppointmentsByDate(
            @Param("doctorId") Long doctorId,
            @Param("appointmentDate") LocalDate appointmentDate);

    // Finds an appointment belonging to a specific patient.
    Optional<Appointment> findByIdAndPatient_Id(
            Long appointmentId,
            Long patientId);

    // Finds an appointment belonging to a specific doctor.
    Optional<Appointment> findByIdAndDoctor_Id(
            Long appointmentId,
            Long doctorId);

    // Retrieves a doctor's booked appointments for the queue.
    @Query("""
            SELECT a FROM Appointment a
            WHERE a.doctor.id = :doctorId
            AND a.slot.slotDate = :appointmentDate
            AND a.status = :status
            ORDER BY a.slot.startTime ASC
            """)
    List<Appointment> findDoctorQueue(
            @Param("doctorId") Long doctorId,
            @Param("appointmentDate") LocalDate appointmentDate,
            @Param("status") AppointmentStatus status);

    // Locks an appointment while its patient manages the booking.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM Appointment a
            WHERE a.id = :appointmentId
            AND a.patient.id = :patientId
            """)
    Optional<Appointment> findByIdAndPatientIdForUpdate(
            @Param("appointmentId") Long appointmentId,
            @Param("patientId") Long patientId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM Appointment a
            WHERE a.id = :appointmentId
            AND a.doctor.id = :doctorId
            """)

    // Locks an appointment while the assigned doctor updates its status.
    Optional<Appointment> findByIdAndDoctorIdForUpdate(
            @Param("appointmentId") Long appointmentId,
            @Param("doctorId") Long doctorId);

}
