package com.example.springhospital.service.impl;

import com.example.springhospital.dto.LoginRequest;
import com.example.springhospital.dto.LoginResponse;
import com.example.springhospital.dto.RegisterRequest;
import com.example.springhospital.model.Department;
import com.example.springhospital.model.RoleType;
import com.example.springhospital.model.User;
import com.example.springhospital.repository.DepartmentRepository;
import com.example.springhospital.repository.DoctorRepository;
import com.example.springhospital.repository.UserRepository;
import com.example.springhospital.service.JwtTokenService;
import com.example.springhospital.service.UserService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {

    private static final String FIXED_SMS_CODE = "123456";
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final JwtTokenService jwtTokenService;

    public UserServiceImpl(UserRepository userRepository, DoctorRepository doctorRepository, DepartmentRepository departmentRepository, JwtTokenService jwtTokenService) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    public LoginResponse register(RegisterRequest request) {
        validateRegisterRequest(request);
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException("手机号已被注册");
        }
        if (!FIXED_SMS_CODE.equals(request.getSmsCode())) {
            throw new IllegalArgumentException("验证码错误");
        }
        User user = new User();
        user.setId(userRepository.nextId());
        user.setUsername(request.getUsername());
        user.setPhone(request.getPhone());
        user.setPassword(request.getPassword());
        user.setRole(resolveRole(request.getRole()));
        user.setRealName(request.getUsername());
        user.setStatus(0);
        user.setCreatedAt(LocalDateTime.now());
        userRepository.save(user);
        if (user.getRole() == RoleType.DOCTOR) {
            createDoctorProfile(user, request.getDepartmentId());
        }
        return buildLoginResponse(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        if (request == null || request.getPhone() == null || request.getPassword() == null) {
            throw new IllegalArgumentException("手机号和密码不能为空");
        }
        User user = userRepository.findByPhone(request.getPhone())
                .orElseThrow(() -> new IllegalArgumentException("手机号或密码错误"));
        if (!user.getPassword().equals(request.getPassword())) {
            throw new IllegalArgumentException("手机号或密码错误");
        }
        return buildLoginResponse(user);
    }

    private void validateRegisterRequest(RegisterRequest request) {
        if (request == null || isBlank(request.getUsername()) || isBlank(request.getPhone()) || isBlank(request.getPassword())) {
            throw new IllegalArgumentException("注册信息不能为空");
        }
    }

    private RoleType resolveRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            return RoleType.PATIENT;
        }
        try {
            return RoleType.valueOf(role.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return RoleType.PATIENT;
        }
    }

    private void createDoctorProfile(User user, Long departmentId) {
        if (departmentId == null) {
            throw new IllegalArgumentException("医生注册时必须选择科室");
        }
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("所选科室不存在"));
        if (doctorRepository.findById(user.getId()).isPresent()) {
            throw new IllegalArgumentException("医生档案已存在");
        }
        com.example.springhospital.model.Doctor doctor = new com.example.springhospital.model.Doctor();
        doctor.setId(user.getId());
        doctor.setUserId(user.getId());
        doctor.setDepartmentId(department.getId());
        doctor.setTitle("住院医师");
        doctor.setSpecialty(department.getName());
        doctor.setCreatedAt(LocalDateTime.now());
        doctorRepository.save(doctor);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private LoginResponse buildLoginResponse(User user) {
        String token = jwtTokenService.createToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getRole());
    }
}
