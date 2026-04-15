package com.example.springhospital.controller;

import com.example.springhospital.common.ApiResponse;
import com.example.springhospital.model.Department;
import com.example.springhospital.model.Doctor;
import com.example.springhospital.model.Slot;
import com.example.springhospital.repository.InMemoryHospitalRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/public")
public class PublicCatalogController {

    @GetMapping("/departments")
    public ApiResponse<List<Department>> departments() {
        return ApiResponse.success(InMemoryHospitalRepository.toList(InMemoryHospitalRepository.DEPARTMENTS));
    }

    @GetMapping("/departments/{departmentId}/doctors")
    public ApiResponse<List<Doctor>> doctors(@PathVariable Long departmentId) {
        List<Doctor> doctors = InMemoryHospitalRepository.DOCTORS.values().stream()
                .filter(item -> item.getDepartmentId().equals(departmentId))
                .collect(Collectors.toList());
        return ApiResponse.success(doctors);
    }

    @GetMapping("/slots")
    public ApiResponse<List<Slot>> slots() {
        return ApiResponse.success(InMemoryHospitalRepository.toList(InMemoryHospitalRepository.SLOTS));
    }
}
