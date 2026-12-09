package com.medicare.service;

import com.medicare.dto.request.BookAppointmentRequest;
import com.medicare.dto.response.AppointmentResponse;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentService {

    AppointmentResponse bookAppointment(
            String patientEmail,
            BookAppointmentRequest request);

    List<AppointmentResponse> getMyAppointments(String patientEmail);

    AppointmentResponse cancelAppointment(
            String patientEmail,
            Long appointmentId);

    AppointmentResponse rescheduleAppointment(
            String patientEmail,
            Long appointmentId,
            Long newSlotId);

    List<AppointmentResponse> getDoctorQueue(String doctorEmail, LocalDate date);

    AppointmentResponse completeAppointment(String doctorEmail, Long appointmentId);

    AppointmentResponse markAppointmentNoShow(String doctorEmail, Long appointmentId);
}