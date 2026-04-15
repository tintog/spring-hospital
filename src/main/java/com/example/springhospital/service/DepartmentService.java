package com.example.springhospital.service;

import com.example.springhospital.dto.DepartmentRequest;
import com.example.springhospital.model.Department;

import java.util.List;

public interface DepartmentService {

    List<Department> list();

    Department create(DepartmentRequest request);

    Department update(Long departmentId, DepartmentRequest request);

    void delete(Long departmentId);
}
