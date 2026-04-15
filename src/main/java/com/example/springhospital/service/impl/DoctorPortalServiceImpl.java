package com.example.springhospital.service.impl;

import com.example.springhospital.dto.DoctorScheduleResponse;
import com.example.springhospital.model.Appointment;
import com.example.springhospital.model.AppointmentStatus;
import com.example.springhospital.model.Department;
import com.example.springhospital.model.Doctor;
import com.example.springhospital.model.Schedule;
import com.example.springhospital.model.User;
import com.example.springhospital.repository.AppointmentRepository;
import com.example.springhospital.repository.DepartmentRepository;
import com.example.springhospital.repository.DoctorRepository;
import com.example.springhospital.repository.ScheduleRepository;
import com.example.springhospital.repository.UserRepository;
import com.example.springhospital.service.DoctorPortalService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DoctorPortalServiceImpl implements DoctorPortalService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final ScheduleRepository scheduleRepository;
    private final AppointmentRepository appointmentRepository;

    public DoctorPortalServiceImpl(DoctorRepository doctorRepository, DepartmentRepository departmentRepository, UserRepository userRepository, ScheduleRepository scheduleRepository, AppointmentRepository appointmentRepository) {
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.scheduleRepository = scheduleRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public Map<String, Object> myProfile(Long doctorUserId) {
        Doctor doctor = findDoctorByUserId(doctorUserId);
        Map<String, Object> profile = new HashMap<>();
        profile.put("doctor", doctor);
        Department department = doctor.getDepartmentId() == null ? null : departmentRepository.findById(doctor.getDepartmentId()).orElse(null);
        profile.put("department", department);
        User user = userRepository.findById(doctor.getUserId()).orElse(null);
        profile.put("user", user);
        return profile;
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
    public List<DoctorScheduleResponse> schedulesByDoctorId(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("医生不存在"));
        Department department = doctor.getDepartmentId() == null ? null : departmentRepository.findById(doctor.getDepartmentId()).orElse(null);
        String doctorName = buildDoctorName(doctor);
        String departmentName = department == null ? null : department.getName();
        return scheduleRepository.findAll().stream()
                .filter(schedule -> schedule.getDoctorId().equals(doctor.getId()))
                .map(schedule -> toScheduleResponse(schedule, doctorName, departmentName, doctor.getDepartmentId()))
                .toList();
    }

    @Override
    public List<Appointment> todayAppointments(Long doctorUserId) {
        Doctor doctor = findDoctorByUserId(doctorUserId);
        return appointmentRepository.findByDoctorIdAndStatus(doctor.getId(), AppointmentStatus.WAIT_VISIT);
    }

    @Override
    public Appointment markCompleted(Long doctorUserId, Long appointmentId) {
        Doctor doctor = findDoctorByUserId(doctorUserId);
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("预约不存在或无权限操作"));
        if (!appointment.getDoctorId().equals(doctor.getId())) {
            throw new IllegalArgumentException("预约不存在或无权限操作");
        }
        if (appointment.getStatus() != AppointmentStatus.WAIT_VISIT) {
            throw new IllegalArgumentException("当前预约状态不可完成");
        }
        appointment.setStatus(AppointmentStatus.COMPLETED);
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

    private DoctorScheduleResponse toScheduleResponse(Schedule schedule, String doctorName, String departmentName, Long departmentId) {
        DoctorScheduleResponse response = new DoctorScheduleResponse();
        response.setId(schedule.getId());
        response.setDoctorId(schedule.getDoctorId());
        response.setDoctorName(doctorName);
        response.setDepartmentId(departmentId);
        response.setDepartmentName(departmentName);
        response.setWorkDate(schedule.getWorkDate());
        response.setTimeSlot(schedule.getTimeSlot());
        response.setMaxPatients(schedule.getMaxPatients());
        response.setCreatedAt(schedule.getCreatedAt());
        return response;
    }

    private String buildDoctorName(Doctor doctor) {
        User user = userRepository.findById(doctor.getUserId()).orElse(null);
        if (user == null) {
            return "医生#" + doctor.getId();
        }
        String realName = user.getRealName();
        String username = user.getUsername();
        if (realName != null && !realName.trim().isEmpty()) {
            return realName;
        }
        return username == null || username.trim().isEmpty() ? "医生#" + doctor.getId() : username;
    }
}
