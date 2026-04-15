package com.example.springhospital.service.impl;

import com.example.springhospital.model.Schedule;
import com.example.springhospital.model.Slot;
import com.example.springhospital.model.SlotStatus;
import com.example.springhospital.repository.ScheduleRepository;
import com.example.springhospital.repository.SlotRepository;

import com.example.springhospital.service.SlotService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SlotServiceImpl implements SlotService {

    private final SlotRepository slotRepository;
    private final ScheduleRepository scheduleRepository;

    public SlotServiceImpl(SlotRepository slotRepository, ScheduleRepository scheduleRepository) {
        this.slotRepository = slotRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @Override
    public List<Slot> list() {
        return slotRepository.findAll();
    }

    @Override
    public List<Slot> listByScheduleId(Long scheduleId) {
        return slotRepository.findByScheduleId(scheduleId);
    }

    @Override
    public List<Slot> generateSlots(Long scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("排班不存在"));

        List<Slot> generated = new ArrayList<>();
        int maxPatients = schedule.getMaxPatients() == null ? 0 : schedule.getMaxPatients();
        if (maxPatients <= 0) {
            return generated;
        }

        for (int i = 0; i < maxPatients; i++) {
            Slot slot = new Slot();
            slot.setId(slotRepository.nextId());
            slot.setScheduleId(scheduleId);
            LocalDateTime baseTime = schedule.getWorkDate().atTime("PM".equalsIgnoreCase(schedule.getTimeSlot()) ? 13 : 9, 0);
            slot.setStartTime(baseTime.plusMinutes(15L * i));
            slot.setEndTime(baseTime.plusMinutes(15L * i + 15));
            slot.setStatus(SlotStatus.AVAILABLE);
            slot.setVersion(1L);
            slot.setCreatedAt(LocalDateTime.now());
            slotRepository.save(slot);
            generated.add(slot);
        }
        return generated;
    }

    @Override
    public void deleteByScheduleId(Long scheduleId) {
        slotRepository.deleteByScheduleId(scheduleId);
    }
}
