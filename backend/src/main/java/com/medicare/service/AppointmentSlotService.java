package com.medicare.service;

import com.medicare.dto.request.CreateAppointmentSlotRequest;
import com.medicare.dto.response.AppointmentSlotResponse;

public interface AppointmentSlotService {

    AppointmentSlotResponse createSlot(
            String doctorEmail,
            CreateAppointmentSlotRequest request
    );
}
