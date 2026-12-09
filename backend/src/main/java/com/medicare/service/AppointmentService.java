package com.medicare.service;

import com.medicare.dto.request.BookAppointmentRequest;
import com.medicare.dto.response.AppointmentResponse;

public interface AppointmentService {

    AppointmentResponse bookAppointment(
            String patientEmail,
            BookAppointmentRequest request
    );
}