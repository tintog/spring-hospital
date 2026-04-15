package com.example.springhospital.controller;

import com.example.springhospital.common.ApiResponse;
import com.example.springhospital.dto.AppointmentDetailResponse;
import com.example.springhospital.dto.AppointmentRequest;
import com.example.springhospital.model.Appointment;
import com.example.springhospital.security.MockAuthContext;
import com.example.springhospital.service.AppointmentService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/patient/appointments")
public class PatientAppointmentController {

    private final AppointmentService appointmentService;

    public PatientAppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public ApiResponse<List<AppointmentDetailResponse>> myAppointments() {
        Long patientId = MockAuthContext.getCurrentUserId();
        return ApiResponse.success(appointmentService.myAppointments(patientId));
    }

    @PostMapping
    public ApiResponse<Appointment> create(@RequestBody AppointmentRequest request) {
        Long patientId = MockAuthContext.getCurrentUserId();
        return ApiResponse.success("预约创建成功", appointmentService.create(patientId, request));
    }

    @PostMapping("/{appointmentId}/pay")
    public ApiResponse<Appointment> pay(@PathVariable Long appointmentId) {
        Long patientId = MockAuthContext.getCurrentUserId();
        return ApiResponse.success("支付成功", appointmentService.pay(patientId, appointmentId));
    }

    @PostMapping("/{appointmentId}/cancel")
    public ApiResponse<Appointment> cancel(@PathVariable Long appointmentId, @RequestParam(required = false) String reason) {
        Long patientId = MockAuthContext.getCurrentUserId();
        return ApiResponse.success("取消成功", appointmentService.cancel(patientId, appointmentId, reason));
    }

    @DeleteMapping("/{appointmentId}")
    public ApiResponse<Appointment> cancelByDelete(@PathVariable Long appointmentId, @RequestParam(required = false) String reason) {
        Long patientId = MockAuthContext.getCurrentUserId();
        return ApiResponse.success("取消成功", appointmentService.cancel(patientId, appointmentId, reason));
    }
}
