package com.example.springhospital.controller;

import com.example.springhospital.common.ApiResponse;
import com.example.springhospital.model.Department;
import com.example.springhospital.model.Doctor;
import com.example.springhospital.model.Slot;
import com.example.springhospital.repository.DepartmentRepository;
import com.example.springhospital.repository.DoctorRepository;
import com.example.springhospital.repository.ScheduleRepository;
import com.example.springhospital.repository.SlotRepository;
import com.example.springhospital.repository.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicCatalogController {

    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final ScheduleRepository scheduleRepository;
    private final SlotRepository slotRepository;

    public PublicCatalogController(DepartmentRepository departmentRepository,
                                   DoctorRepository doctorRepository,
                                   UserRepository userRepository,
                                   ScheduleRepository scheduleRepository,
                                   SlotRepository slotRepository) {
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
        this.scheduleRepository = scheduleRepository;
        this.slotRepository = slotRepository;
    }

    @GetMapping("/departments")
    public ApiResponse<List<Department>> departments() {
        return ApiResponse.success(departmentRepository.findAll());
    }

    @GetMapping("/departments/{departmentId}/doctors")
    public ApiResponse<List<Map<String, Object>>> doctors(@PathVariable Long departmentId) {
        List<Map<String, Object>> doctors = doctorRepository.findAll().stream()
                .filter(item -> item.getDepartmentId() != null && item.getDepartmentId().equals(departmentId))
                .map(item -> {
                    Map<String, Object> doctor = new HashMap<>();
                    doctor.put("id", item.getId());
                    doctor.put("userId", item.getUserId());
                    doctor.put("departmentId", item.getDepartmentId());
                    doctor.put("title", item.getTitle());
                    doctor.put("specialty", item.getSpecialty());
                    doctor.put("createdAt", item.getCreatedAt());
                    userRepository.findById(item.getUserId()).ifPresent(user -> {
                        doctor.put("username", user.getUsername());
                        doctor.put("realName", user.getRealName());
                        doctor.put("doctorName", user.getRealName() == null || user.getRealName().isBlank() ? user.getUsername() : user.getRealName());
                    });
                    return doctor;
                })
                .toList();
        return ApiResponse.success(doctors);
    }

    @GetMapping("/doctors/{doctorId}/schedules")
    public ApiResponse<List<Map<String, Object>>> schedulesByDoctor(@PathVariable Long doctorId,
                                                                    @RequestParam(required = false) String workDate,
                                                                    @RequestParam(required = false) Long departmentId) {
        LocalDate targetDate = workDate == null || workDate.isBlank() ? null : LocalDate.parse(workDate);
        List<Map<String, Object>> schedules = scheduleRepository.findAll().stream()
                .filter(item -> item.getDoctorId().equals(doctorId))
                .filter(item -> departmentId == null || doctorRepository.findById(item.getDoctorId())
                        .map(doctor -> departmentId.equals(doctor.getDepartmentId()))
                        .orElse(false))
                .filter(item -> targetDate == null || targetDate.equals(item.getWorkDate()))
                .map(item -> {
                    Map<String, Object> schedule = new HashMap<>();
                    schedule.put("id", item.getId());
                    schedule.put("doctorId", item.getDoctorId());
                    schedule.put("workDate", item.getWorkDate());
                    schedule.put("timeSlot", item.getTimeSlot());
                    schedule.put("maxPatients", item.getMaxPatients());
                    schedule.put("createdAt", item.getCreatedAt());
                    doctorRepository.findById(item.getDoctorId()).ifPresent(doctor -> {
                        schedule.put("departmentId", doctor.getDepartmentId());
                        schedule.put("doctorName", userRepository.findById(doctor.getUserId())
                                .map(user -> user.getRealName() == null || user.getRealName().isBlank() ? user.getUsername() : user.getRealName())
                                .orElse("医生#" + doctor.getId()));
                    });
                    return schedule;
                })
                .toList();
        return ApiResponse.success(schedules);
    }

    @GetMapping("/slots")
    public ApiResponse<List<Slot>> slots() {
        return ApiResponse.success(slotRepository.findAll());
    }
}
