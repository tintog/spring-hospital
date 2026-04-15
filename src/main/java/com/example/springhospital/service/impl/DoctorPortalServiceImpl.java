package com.example.springhospital.service.impl;

import com.example.springhospital.model.Appointment;
import com.example.springhospital.model.Doctor;
import com.example.springhospital.model.Schedule;
import com.example.springhospital.repository.AppointmentRepository;
import com.example.springhospital.repository.DoctorRepository;
import com.example.springhospital.repository.ScheduleRepository;
import com.example.springhospital.service.DoctorPortalService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DoctorPortalServiceImpl implements DoctorPortalService {

    private final DoctorRepository doctorRepository;
    private final ScheduleRepository scheduleRepository;
    private final AppointmentRepository appointmentRepository;

    public DoctorPortalServiceImpl(DoctorRepository doctorRepository, ScheduleRepository scheduleRepository, AppointmentRepository appointmentRepository) {
        this.doctorRepository = doctorRepository;
        this.scheduleRepository = scheduleRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public List<Schedule> mySchedules(Long doctorUserId) {
        Doctor doctor = findDoctorByUserId(doctorUserId);
        LocalDate today = LocalDate.now();
        LocalDate weekEnd = today.plusDays(7);
        return scheduleRepository.findAll().stream()
                .filter(schedule -> schedule.getDoctorId().equals(doctor.getId()))
                .filter(schedule -> !schedule.getWorkDate().isBefore(today) && !schedule.getWorkDate().isAfter(weekEnd))
                .toList();
    }

    @Override
    public List<Appointment> todayAppointments(Long doctorUserId) {
        Doctor doctor = findDoctorByUserId(doctorUserId);
        return appointmentRepository.findByDoctorIdAndStatus(doctor.getId(), "待就诊");
    }

    @Override
    public Appointment markCompleted(Long doctorUserId, Long appointmentId) {
        Doctor doctor = findDoctorByUserId(doctorUserId);
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("预约不存在或无权限操作"));
        if (!appointment.getDoctorId().equals(doctor.getId())) {
            throw new IllegalArgumentException("预约不存在或无权限操作");
        }
        if (!"待就诊".equals(appointment.getStatus())) {
            throw new IllegalArgumentException("当前预约状态不可完成");
        }
        appointment.setStatus("已完成");
        appointment.setUpdatedAt(LocalDateTime.now());
        appointmentRepository.update(appointment);
        return appointment;
    }

    private Doctor findDoctorByUserId(Long doctorUserId) {
        return doctorRepository.findAll().stream()
                .filter(doctor -> doctor.getUserId().equals(doctorUserId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("医生不存在"));
    }
}
