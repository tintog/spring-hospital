package com.example.springhospital.service.impl;

import com.example.springhospital.dto.DepartmentRequest;
import com.example.springhospital.model.Department;
import com.example.springhospital.repository.DepartmentRepository;
import com.example.springhospital.repository.InMemoryHospitalRepository;
import com.example.springhospital.service.DepartmentService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentServiceImpl(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Override
    public List<Department> list() {
        return departmentRepository.findAll();
    }

    @Override
    public Department create(DepartmentRequest request) {
        validate(request);
        Department department = new Department();
        department.setId(InMemoryHospitalRepository.nextId());
        department.setName(request.getName());
        department.setDescription(request.getDescription());
        department.setCreatedAt(LocalDateTime.now());
        return departmentRepository.save(department);
    }

    @Override
    public Department update(Long departmentId, DepartmentRequest request) {
        validate(request);
        Department department = findDepartment(departmentId);
        department.setName(request.getName());
        department.setDescription(request.getDescription());
        departmentRepository.update(department);
        return department;
    }

    @Override
    public void delete(Long departmentId) {
        if (departmentRepository.delete(departmentId) == 0) {
            throw new IllegalArgumentException("科室不存在");
        }
    }

    private Department findDepartment(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("科室不存在"));
    }

    private void validate(DepartmentRequest request) {
        if (request == null || request.getName() == null || request.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("科室名称不能为空");
        }
    }
}
