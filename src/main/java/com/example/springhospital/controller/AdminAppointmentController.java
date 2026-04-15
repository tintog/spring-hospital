package com.example.springhospital.controller;

import com.example.springhospital.common.ApiResponse;
import com.example.springhospital.dto.AppointmentAdminQuery;
import com.example.springhospital.dto.AppointmentListItemResponse;
import com.example.springhospital.model.Appointment;
import com.example.springhospital.service.AdminPortalService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/appointments")
public class AdminAppointmentController {

    private final AdminPortalService adminPortalService;

    public AdminAppointmentController(AdminPortalService adminPortalService) {
        this.adminPortalService = adminPortalService;
    }

    @PostMapping("/search")
    public ApiResponse<List<AppointmentListItemResponse>> list(@RequestBody AppointmentAdminQuery query) {
        return ApiResponse.success(adminPortalService.listAppointments(query));
    }

    @DeleteMapping("/{appointmentId}")
    public ApiResponse<Appointment> cancel(@PathVariable Long appointmentId, @RequestParam(required = false) String reason) {
        return ApiResponse.success("取消成功", adminPortalService.cancelAppointment(0L, appointmentId, reason));
    }

    @GetMapping("/statistics")
    public ApiResponse<Map<String, Long>> statistics() {
        return ApiResponse.success(adminPortalService.statistics());
    }

    @GetMapping("/blacklists")
    public ApiResponse<List<String>> blacklists() {
        return ApiResponse.success(adminPortalService.blacklists());
    }

    @GetMapping("/audits")
    public ApiResponse<List<String>> audits() {
        return ApiResponse.success(adminPortalService.auditEvents());
    }
}
