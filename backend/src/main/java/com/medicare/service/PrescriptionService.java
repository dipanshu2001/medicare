package com.medicare.service;

import com.medicare.dto.request.CreatePrescriptionRequest;
import com.medicare.dto.response.PrescriptionResponse;

import java.util.List;

public interface PrescriptionService {

    PrescriptionResponse createPrescription(
            String doctorEmail,
            Long appointmentId,
            CreatePrescriptionRequest request);

    List<PrescriptionResponse> getMyPrescriptions(String patientEmail);

    PrescriptionResponse getPrescriptionById(
            String userEmail,
            Long prescriptionId);

    List<PrescriptionResponse> getDoctorPrescriptions(String doctorEmail);

    PrescriptionResponse updatePrescription(
            String doctorEmail,
            Long prescriptionId,
            CreatePrescriptionRequest request);
}
