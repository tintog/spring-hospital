package com.example.springhospital.service.impl;

import com.example.springhospital.dto.DoctorListItemResponse;
import com.example.springhospital.dto.DoctorRequest;
import com.example.springhospital.model.Department;
import com.example.springhospital.model.Doctor;
import com.example.springhospital.model.User;
import com.example.springhospital.model.RoleType;
import com.example.springhospital.repository.DepartmentRepository;
import com.example.springhospital.repository.DoctorRepository;
import com.example.springhospital.repository.InMemoryHospitalRepository;
import com.example.springhospital.repository.UserRepository;
import com.example.springhospital.service.DoctorAdminService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DoctorAdminServiceImpl implements DoctorAdminService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    public DoctorAdminServiceImpl(DoctorRepository doctorRepository, DepartmentRepository departmentRepository, UserRepository userRepository) {
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<DoctorListItemResponse> list() {
        return doctorRepository.findAll().stream().map(this::toListItem).toList();
    }

    @Override
    public Doctor create(DoctorRequest request) {
        validate(request);
        ensureDepartmentExists(request.getDepartmentId());

        User user = new User();
        user.setId(InMemoryHospitalRepository.nextId());
        user.setUsername(buildUsername(request));
        user.setPhone(request.getPhone());
        user.setPassword("123456");
        user.setRole(RoleType.DOCTOR);
        user.setRealName(request.getRealName());
        user.setStatus(1);
        user.setCreatedAt(LocalDateTime.now());
        userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setId(InMemoryHospitalRepository.nextId());
        doctor.setUserId(user.getId());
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
        doctor.setDepartmentId(request.getDepartmentId());
        doctor.setTitle(request.getTitle());
        doctor.setSpecialty(request.getSpecialty());
        doctorRepository.update(doctor);

        userRepository.findById(doctor.getUserId()).ifPresent(user -> {
            if (request.getRealName() != null && !request.getRealName().trim().isEmpty()) {
                user.setRealName(request.getRealName().trim());
            }
            if (request.getPhone() != null && !request.getPhone().trim().isEmpty()) {
                user.setPhone(request.getPhone().trim());
            }
            userRepository.update(user);
        });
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

    private DoctorListItemResponse toListItem(Doctor doctor) {
        DoctorListItemResponse response = new DoctorListItemResponse();
        response.setId(doctor.getId());
        response.setUserId(doctor.getUserId());
        response.setDepartmentId(doctor.getDepartmentId());
        response.setTitle(doctor.getTitle());
        response.setSpecialty(doctor.getSpecialty());
        userRepository.findById(doctor.getUserId()).ifPresent(user -> {
            response.setUsername(user.getUsername());
            response.setRealName(user.getRealName());
            response.setDisplayName(buildDoctorDisplayName(user));
        });
        departmentRepository.findById(doctor.getDepartmentId()).ifPresent(department -> response.setDepartmentName(department.getName()));
        if (response.getDisplayName() == null) {
            response.setDisplayName(buildFallbackDoctorDisplayName(doctor));
        }
        return response;
    }

    private String buildDoctorDisplayName(User user) {
        String realName = user.getRealName();
        String username = user.getUsername();
        if (realName != null && !realName.trim().isEmpty()) {
            return realName + (username == null || username.trim().isEmpty() ? "" : "（" + username + "）");
        }
        return username == null || username.trim().isEmpty() ? "未知医生" : username;
    }

    private String buildFallbackDoctorDisplayName(Doctor doctor) {
        return "医生#" + doctor.getId();
    }

    private void validate(DoctorRequest request) {
        if (request == null || request.getDepartmentId() == null || request.getTitle() == null || request.getRealName() == null || request.getRealName().trim().isEmpty()) {
            throw new IllegalArgumentException("医生信息不完整");
        }
    }

    private String buildUsername(DoctorRequest request) {
        String base = request.getPhone();
        if (base != null && !base.trim().isEmpty()) {
            return base.trim();
        }
        return request.getRealName().trim();
    }
}
