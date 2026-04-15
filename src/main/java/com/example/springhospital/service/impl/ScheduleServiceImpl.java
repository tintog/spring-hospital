package com.example.springhospital.service.impl;

import com.example.springhospital.dto.ScheduleListItemResponse;
import com.example.springhospital.dto.ScheduleRequest;
import com.example.springhospital.model.Department;
import com.example.springhospital.model.Doctor;
import com.example.springhospital.model.Schedule;
import com.example.springhospital.model.Slot;
import com.example.springhospital.model.User;
import com.example.springhospital.repository.DepartmentRepository;
import com.example.springhospital.repository.DoctorRepository;
import com.example.springhospital.repository.InMemoryHospitalRepository;
import com.example.springhospital.repository.ScheduleRepository;
import com.example.springhospital.repository.UserRepository;
import com.example.springhospital.service.ScheduleService;
import com.example.springhospital.service.SlotService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ScheduleServiceImpl implements ScheduleService {

    private final SlotService slotService;
    private final ScheduleRepository scheduleRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    public ScheduleServiceImpl(SlotService slotService, ScheduleRepository scheduleRepository, DoctorRepository doctorRepository, DepartmentRepository departmentRepository, UserRepository userRepository) {
        this.slotService = slotService;
        this.scheduleRepository = scheduleRepository;
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<ScheduleListItemResponse> list() {
        return scheduleRepository.findAll().stream().map(this::toListItem).toList();
    }

    @Override
    @Transactional
    public Schedule create(ScheduleRequest request) {
        validate(request);
        ensureDoctorExists(request.getDoctorId());

        Schedule schedule = new Schedule();
        schedule.setId(scheduleRepository.nextId());
        schedule.setDoctorId(request.getDoctorId());
        schedule.setWorkDate(request.getWorkDate());
        schedule.setTimeSlot(request.getTimeSlot());
        schedule.setMaxPatients(request.getMaxPatients());
        schedule.setCreatedAt(LocalDateTime.now());
        scheduleRepository.save(schedule);

        List<Slot> generatedSlots = slotService.generateSlots(schedule.getId());
        if (generatedSlots.isEmpty() && request.getMaxPatients() != null && request.getMaxPatients() > 0) {
            throw new IllegalStateException("排班已保存，但号源生成失败");
        }
        return schedule;
    }

    @Override
    @Transactional
    public Schedule update(Long scheduleId, ScheduleRequest request) {
        validate(request);
        ensureDoctorExists(request.getDoctorId());
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("排班不存在"));
        schedule.setDoctorId(request.getDoctorId());
        schedule.setWorkDate(request.getWorkDate());
        schedule.setTimeSlot(request.getTimeSlot());
        schedule.setMaxPatients(request.getMaxPatients());
        int updated = scheduleRepository.update(schedule);
        if (updated == 0) {
            throw new IllegalStateException("排班更新失败，未修改任何记录");
        }
        slotService.deleteByScheduleId(scheduleId);
        List<Slot> generatedSlots = slotService.generateSlots(schedule.getId());
        if (generatedSlots.isEmpty() && request.getMaxPatients() != null && request.getMaxPatients() > 0) {
            throw new IllegalStateException("排班已更新，但号源生成失败");
        }
        return schedule;
    }

    @Override
    public void delete(Long scheduleId) {
        if (scheduleRepository.delete(scheduleId) == 0) {
            throw new IllegalArgumentException("排班不存在");
        }
    }

    private void ensureDoctorExists(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("关联医生不存在"));
    }

    private ScheduleListItemResponse toListItem(Schedule schedule) {
        ScheduleListItemResponse response = new ScheduleListItemResponse();
        response.setId(schedule.getId());
        response.setDoctorId(schedule.getDoctorId());
        response.setWorkDate(schedule.getWorkDate());
        response.setTimeSlot(schedule.getTimeSlot());
        response.setMaxPatients(schedule.getMaxPatients());
        response.setCreatedAt(schedule.getCreatedAt());
        doctorRepository.findById(schedule.getDoctorId()).ifPresent(doctor -> {
            response.setDoctorDisplayName(buildDoctorDisplayName(doctor));
            userRepository.findById(doctor.getUserId()).ifPresent(user -> response.setDoctorName(buildDoctorName(user)));
            departmentRepository.findById(doctor.getDepartmentId()).ifPresent(department -> {
                response.setDepartmentId(department.getId());
                response.setDepartmentName(department.getName());
            });
        });
        if (response.getDoctorDisplayName() == null) {
            response.setDoctorDisplayName("医生#" + schedule.getDoctorId());
        }
        return response;
    }

    private String buildDoctorDisplayName(Doctor doctor) {
        String name = userRepository.findById(doctor.getUserId()).map(this::buildDoctorName).orElse(null);
        return name == null ? "医生#" + doctor.getId() : name;
    }

    private String buildDoctorName(User user) {
        String realName = user.getRealName();
        String username = user.getUsername();
        if (realName != null && !realName.trim().isEmpty()) {
            return realName + (username == null || username.trim().isEmpty() ? "" : "（" + username + "）");
        }
        return username == null || username.trim().isEmpty() ? "未知医生" : username;
    }

    private void validate(ScheduleRequest request) {
        if (request == null || request.getDoctorId() == null || request.getWorkDate() == null || request.getTimeSlot() == null || request.getMaxPatients() == null) {
            throw new IllegalArgumentException("排班信息不完整");
        }
    }
}
