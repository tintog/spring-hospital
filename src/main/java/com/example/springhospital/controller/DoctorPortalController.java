package com.example.springhospital.controller;

import com.example.springhospital.common.ApiResponse;
import com.example.springhospital.dto.DoctorScheduleResponse;
import com.example.springhospital.model.Appointment;
import com.example.springhospital.model.Schedule;
import com.example.springhospital.security.MockAuthContext;
import com.example.springhospital.service.DoctorPortalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctor")
public class DoctorPortalController {

    private final DoctorPortalService doctorPortalService;

    public DoctorPortalController(DoctorPortalService doctorPortalService) {
        this.doctorPortalService = doctorPortalService;
    }

    @GetMapping("/profile")
    public ApiResponse<Map<String, Object>> myProfile() {
        Long doctorUserId = MockAuthContext.getCurrentUserId();
        return ApiResponse.success(doctorPortalService.myProfile(doctorUserId));
    }

    @GetMapping("/schedules")
    public ApiResponse<List<Schedule>> mySchedules() {
        Long doctorUserId = MockAuthContext.getCurrentUserId();
        return ApiResponse.success(doctorPortalService.mySchedules(doctorUserId));
    }

    @GetMapping("/doctors/{doctorId}/schedules")
    public ApiResponse<List<DoctorScheduleResponse>> schedulesByDoctor(@PathVariable Long doctorId) {
        return ApiResponse.success(doctorPortalService.schedulesByDoctorId(doctorId));
    }

    @GetMapping("/appointments/today")
    public ApiResponse<List<Appointment>> todayAppointments() {
        Long doctorUserId = MockAuthContext.getCurrentUserId();
        return ApiResponse.success(doctorPortalService.todayAppointments(doctorUserId));
    }

    @PostMapping("/appointments/{appointmentId}/complete")
    public ApiResponse<Appointment> complete(@PathVariable Long appointmentId) {
        Long doctorUserId = MockAuthContext.getCurrentUserId();
        return ApiResponse.success("已完成", doctorPortalService.markCompleted(doctorUserId, appointmentId));
    }
}
