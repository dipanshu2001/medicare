package com.medicare.repository;

import com.medicare.entity.Prescription;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrescriptionRepository
        extends JpaRepository<Prescription, Long> {

    // Checks whether an appointment already has a prescription.
    boolean existsByAppointment_Id(Long appointmentId);

    // Retrieves a prescription belonging to a particular patient.
    Optional<Prescription> findByIdAndAppointment_Patient_Id(
            Long prescriptionId,
            Long patientId);

    // Retrieves all prescriptions belonging to a patient.
    List<Prescription> findByAppointment_Patient_IdOrderByPrescribedAtDesc(
            Long patientId);

    // Retrieves a prescription for an appointment.
    Optional<Prescription> findByAppointment_Id(Long appointmentId);

    // Retrieves prescriptions written by a particular doctor.
    List<Prescription> findByAppointment_Doctor_IdOrderByPrescribedAtDesc(
            Long doctorId);
}
