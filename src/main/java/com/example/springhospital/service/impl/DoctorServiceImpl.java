package com.example.springhospital.service.impl;

import com.example.springhospital.dto.DoctorRequest;
import com.example.springhospital.model.Department;
import com.example.springhospital.model.Doctor;
import com.example.springhospital.repository.InMemoryHospitalRepository;
import com.example.springhospital.service.DoctorService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DoctorServiceImpl implements DoctorService {

    @Override
    public List<Doctor> list() {
        return InMemoryHospitalRepository.toList(InMemoryHospitalRepository.DOCTORS);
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
        InMemoryHospitalRepository.DOCTORS.put(doctor.getId(), doctor);
        return doctor;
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
        return doctor;
    }

    @Override
    public void delete(Long doctorId) {
        if (InMemoryHospitalRepository.DOCTORS.remove(doctorId) == null) {
            throw new IllegalArgumentException("医生不存在");
        }
    }

    private Doctor findDoctor(Long doctorId) {
        Doctor doctor = InMemoryHospitalRepository.DOCTORS.get(doctorId);
        if (doctor == null) {
            throw new IllegalArgumentException("医生不存在");
        }
        return doctor;
    }

    private void ensureDepartmentExists(Long departmentId) {
        Department department = InMemoryHospitalRepository.DEPARTMENTS.get(departmentId);
        if (department == null) {
            throw new IllegalArgumentException("关联科室不存在");
        }
    }

    private void validate(DoctorRequest request) {
        if (request == null || request.getDepartmentId() == null || request.getTitle() == null) {
            throw new IllegalArgumentException("医生信息不完整");
        }
    }
}
