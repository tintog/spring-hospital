package com.example.springhospital.service;

import com.example.springhospital.dto.AppointmentDetailResponse;
import com.example.springhospital.dto.AppointmentRequest;
import com.example.springhospital.model.Appointment;

import java.util.List;

public interface AppointmentService {

    Appointment create(Long patientId, AppointmentRequest request);

    Appointment pay(Long patientId, Long appointmentId);

    Appointment cancel(Long patientId, Long appointmentId, String cancelReason);

    List<AppointmentDetailResponse> myAppointments(Long patientId);
}
