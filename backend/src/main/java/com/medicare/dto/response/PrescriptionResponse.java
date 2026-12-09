package com.medicare.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record PrescriptionResponse(
        Long prescriptionId,
        Long appointmentId,
        Long patientId,
        String patientName,
        Long doctorId,
        String doctorName,
        String diagnosis,
        String advice,
        LocalDate followUpDate,
        LocalDateTime prescribedAt,
        List<PrescriptionItemResponse> items
) {}
