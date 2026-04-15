package com.example.springhospital.service;

import com.example.springhospital.dto.DoctorScheduleResponse;
import com.example.springhospital.model.Appointment;
import com.example.springhospital.model.Schedule;

import java.util.List;
import java.util.Map;

public interface DoctorPortalService {

    Map<String, Object> myProfile(Long doctorUserId);

    List<Schedule> mySchedules(Long doctorUserId);

    List<DoctorScheduleResponse> schedulesByDoctorId(Long doctorId);

    List<Appointment> todayAppointments(Long doctorUserId);

    Appointment markCompleted(Long doctorUserId, Long appointmentId);
}
