package com.example.springhospital.service.impl;

import com.example.springhospital.dto.DoctorRequest;
import com.example.springhospital.model.Department;
import com.example.springhospital.model.Doctor;
import com.example.springhospital.repository.DepartmentRepository;
import com.example.springhospital.repository.DoctorRepository;
import com.example.springhospital.repository.InMemoryHospitalRepository;
import com.example.springhospital.service.DoctorAdminService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DoctorAdminServiceImpl implements DoctorAdminService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;

    public DoctorAdminServiceImpl(DoctorRepository doctorRepository, DepartmentRepository departmentRepository) {
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
    }

    @Override
    public List<Doctor> list() {
        return doctorRepository.findAll();
    }

    @Override
    public Doctor create(DoctorRequest request) {
        validate(request);
        ensureDepartmentExists(request.getDepartmentId());
        Doctor doctor = new Doctor();
        doctor.setId(InMemoryHospitalRepository.nextId());
        doctor.setUserId(request.getUserId());
        doctor.setDepartmentId(request.getDepartmentId());
        doctor.setTitle(request.getTitle());
        doctor.setSpecialty(request.getSpecialty());
        doctor.setCreatedAt(LocalDateTime.now());
        return doctorRepository.save(doctor);
    }

    @Override
    public Doctor update(Long doctorId, DoctorRequest request) {
        validate(request);
        ensureDepartmentExists(request.getDepartmentId());
        Doctor doctor = findDoctor(doctorId);
        doctor.setUserId(request.getUserId());
        doctor.setDepartmentId(request.getDepartmentId());
        doctor.setTitle(request.getTitle());
        doctor.setSpecialty(request.getSpecialty());
        doctorRepository.update(doctor);
        return doctor;
    }

    @Override
    public void delete(Long doctorId) {
        if (doctorRepository.delete(doctorId) == 0) {
            throw new IllegalArgumentException("医生不存在");
        }
    }

    private Doctor findDoctor(Long doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("医生不存在"));
    }

    private void ensureDepartmentExists(Long departmentId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("关联科室不存在"));
    }

    private void validate(DoctorRequest request) {
        if (request == null || request.getDepartmentId() == null || request.getTitle() == null) {
            throw new IllegalArgumentException("医生信息不完整");
        }
    }
}
