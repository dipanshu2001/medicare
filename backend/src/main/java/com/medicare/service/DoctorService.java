
package com.medicare.service;

import com.medicare.dto.request.CreateDoctorRequest;
import com.medicare.dto.request.UpdateDoctorProfileRequest;
import com.medicare.dto.response.DoctorPageResponse;
import com.medicare.dto.response.DoctorResponse;

import java.math.BigDecimal;

public interface DoctorService {

    DoctorResponse createDoctor(CreateDoctorRequest request);

    DoctorPageResponse searchDoctors(
            String keyword,
            String specialization,
            BigDecimal minFee,
            BigDecimal maxFee,
            Integer minExperience,
            BigDecimal minRating,
            Boolean available,
            int page,
            int size,
            String sortBy,
            String sortDirection
    );

    DoctorResponse getDoctorById(Long doctorId);

    DoctorResponse getMyProfile(String email);

    DoctorResponse updateMyProfile(
            String email,
            UpdateDoctorProfileRequest request
    );
}
