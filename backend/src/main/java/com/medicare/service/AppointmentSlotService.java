package com.medicare.service;

import java.time.LocalDate;
import java.util.List;

import com.medicare.dto.request.CreateAppointmentSlotRequest;
import com.medicare.dto.response.AppointmentSlotResponse;

public interface AppointmentSlotService {

    AppointmentSlotResponse createSlot(
            String doctorEmail,
            CreateAppointmentSlotRequest request);

    List<AppointmentSlotResponse> getMySlots(
            String doctorEmail,
            LocalDate startDate,
            LocalDate endDate);

    List<AppointmentSlotResponse> getAvailableSlots(
            Long doctorId,
            LocalDate date);
}
