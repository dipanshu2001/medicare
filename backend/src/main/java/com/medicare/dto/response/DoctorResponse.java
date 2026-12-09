
package com.medicare.dto.response;

import java.math.BigDecimal;

public record DoctorResponse(

        Long id,
        String fullName,
        String email,
        String specialization,
        String qualification,
        Integer experienceYears,
        BigDecimal consultationFee,
        BigDecimal averageRating,
        String bio,
        Boolean acceptingAppointments

) {
}
