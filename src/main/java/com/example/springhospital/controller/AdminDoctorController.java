package com.example.springhospital.controller;

import com.example.springhospital.common.ApiResponse;
import com.example.springhospital.dto.DoctorListItemResponse;
import com.example.springhospital.dto.DoctorRequest;
import com.example.springhospital.model.Doctor;
import com.example.springhospital.service.DoctorAdminService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/doctors")
public class AdminDoctorController {

    private final DoctorAdminService doctorAdminService;

    public AdminDoctorController(DoctorAdminService doctorAdminService) {
        this.doctorAdminService = doctorAdminService;
    }

    @GetMapping
    public ApiResponse<List<DoctorListItemResponse>> list() {
        return ApiResponse.success(doctorAdminService.list());
    }

    @PostMapping
    public ApiResponse<Doctor> create(@RequestBody DoctorRequest request) {
        return ApiResponse.success("创建成功", doctorAdminService.create(request));
    }

    @PutMapping("/{doctorId}")
    public ApiResponse<Doctor> update(@PathVariable Long doctorId, @RequestBody DoctorRequest request) {
        return ApiResponse.success("更新成功", doctorAdminService.update(doctorId, request));
    }

    @DeleteMapping("/{doctorId}")
    public ApiResponse<String> delete(@PathVariable Long doctorId) {
        doctorAdminService.delete(doctorId);
        return ApiResponse.success("删除成功", "ok");
    }
}
