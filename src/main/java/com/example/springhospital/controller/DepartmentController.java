package com.example.springhospital.controller;

import com.example.springhospital.common.ApiResponse;
import com.example.springhospital.model.Department;
import com.example.springhospital.repository.InMemoryHospitalRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    @GetMapping
    public ApiResponse<List<Department>> list() {
        return ApiResponse.success(InMemoryHospitalRepository.toList(InMemoryHospitalRepository.DEPARTMENTS));
    }
}
