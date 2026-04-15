package com.example.springhospital.service.impl;

import com.example.springhospital.dto.ScheduleRequest;
import com.example.springhospital.model.Doctor;
import com.example.springhospital.model.Schedule;
import com.example.springhospital.repository.DoctorRepository;
import com.example.springhospital.repository.InMemoryHospitalRepository;
import com.example.springhospital.repository.ScheduleRepository;
import com.example.springhospital.service.ScheduleService;
import com.example.springhospital.service.SlotService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ScheduleServiceImpl implements ScheduleService {

    private final SlotService slotService;
    private final ScheduleRepository scheduleRepository;
    private final DoctorRepository doctorRepository;

    public ScheduleServiceImpl(SlotService slotService, ScheduleRepository scheduleRepository, DoctorRepository doctorRepository) {
        this.slotService = slotService;
        this.scheduleRepository = scheduleRepository;
        this.doctorRepository = doctorRepository;
    }

    @Override
    public List<Schedule> list() {
        return scheduleRepository.findAll();
    }

    @Override
    public Schedule create(ScheduleRequest request) {
        validate(request);
        ensureDoctorExists(request.getDoctorId());

        Schedule schedule = new Schedule();
        schedule.setId(InMemoryHospitalRepository.nextId());
        schedule.setDoctorId(request.getDoctorId());
        schedule.setWorkDate(request.getWorkDate());
        schedule.setTimeSlot(request.getTimeSlot());
        schedule.setMaxPatients(request.getMaxPatients());
        schedule.setCreatedAt(LocalDateTime.now());
        scheduleRepository.save(schedule);

        slotService.generateSlots(schedule.getId());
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

    private void validate(ScheduleRequest request) {
        if (request == null || request.getDoctorId() == null || request.getWorkDate() == null || request.getTimeSlot() == null || request.getMaxPatients() == null) {
            throw new IllegalArgumentException("排班信息不完整");
        }
    }
}
