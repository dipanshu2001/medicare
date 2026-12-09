package com.medicare.dto.response;

public record PrescriptionItemResponse(
        Long medicineId,
        String medicineName,
        String prescribedStrength,
        String dosage,
        String frequency,
        Integer durationDays,
        String instructions
) {}
