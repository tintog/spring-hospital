package com.example.springhospital.service;

import com.example.springhospital.dto.AppointmentAdminQuery;
import com.example.springhospital.dto.AppointmentListItemResponse;
import com.example.springhospital.model.Appointment;

import java.util.List;
import java.util.Map;

public interface AdminPortalService {

    List<AppointmentListItemResponse> listAppointments(AppointmentAdminQuery query);

    Appointment cancelAppointment(Long adminUserId, Long appointmentId, String cancelReason);

    Map<String, Long> statistics();

    List<String> blacklists();

    List<String> auditEvents();
}
