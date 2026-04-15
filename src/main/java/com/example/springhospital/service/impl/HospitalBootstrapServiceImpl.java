package com.example.springhospital.service.impl;

import com.example.springhospital.model.Department;
import com.example.springhospital.model.Doctor;
import com.example.springhospital.model.Schedule;
import com.example.springhospital.model.Slot;
import com.example.springhospital.model.SlotStatus;
import com.example.springhospital.repository.InMemoryHospitalRepository;
import com.example.springhospital.service.HospitalBootstrapService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class HospitalBootstrapServiceImpl implements HospitalBootstrapService {

    @Override
    public void initDemoData() {
        if (!InMemoryHospitalRepository.DEPARTMENTS.isEmpty()) {
            return;
        }

        Department department = new Department();
        department.setId(InMemoryHospitalRepository.nextId());
        department.setName("内科");
        department.setDescription("常见内科疾病就诊");
        department.setCreatedAt(LocalDateTime.now());
        InMemoryHospitalRepository.DEPARTMENTS.put(department.getId(), department);

        Doctor doctor = new Doctor();
        doctor.setId(InMemoryHospitalRepository.nextId());
        doctor.setUserId(1001L);
        doctor.setDepartmentId(department.getId());
        doctor.setTitle("副主任医师");
        doctor.setSpecialty("呼吸系统疾病");
        doctor.setCreatedAt(LocalDateTime.now());
        InMemoryHospitalRepository.DOCTORS.put(doctor.getId(), doctor);

        Schedule schedule = new Schedule();
        schedule.setId(InMemoryHospitalRepository.nextId());
        schedule.setDoctorId(doctor.getId());
        schedule.setWorkDate(LocalDate.now().plusDays(1));
        schedule.setTimeSlot("AM");
        schedule.setMaxPatients(10);
        schedule.setCreatedAt(LocalDateTime.now());
        InMemoryHospitalRepository.SCHEDULES.put(schedule.getId(), schedule);

        for (int i = 0; i < 3; i++) {
            Slot slot = new Slot();
            slot.setId(InMemoryHospitalRepository.nextId());
            slot.setScheduleId(schedule.getId());
            slot.setStartTime(LocalDateTime.now().plusDays(1).withHour(9 + i).withMinute(0));
            slot.setEndTime(LocalDateTime.now().plusDays(1).withHour(9 + i).withMinute(30));
            slot.setStatus(SlotStatus.AVAILABLE);
            slot.setVersion(1L);
            slot.setCreatedAt(LocalDateTime.now());
            InMemoryHospitalRepository.SLOTS.put(slot.getId(), slot);
        }
    }
}
