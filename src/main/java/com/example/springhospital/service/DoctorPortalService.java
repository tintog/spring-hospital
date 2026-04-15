package com.example.springhospital.service;

import com.example.springhospital.model.Appointment;
import com.example.springhospital.model.Schedule;

import java.util.List;

public interface DoctorPortalService {

    List<Schedule> mySchedules(Long doctorUserId);

    List<Appointment> todayAppointments(Long doctorUserId);

    Appointment markCompleted(Long doctorUserId, Long appointmentId);
}
