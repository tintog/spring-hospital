package com.example.springhospital.service;

import com.example.springhospital.model.Slot;

import java.util.List;

public interface SlotService {

    List<Slot> list();

    List<Slot> listByScheduleId(Long scheduleId);

    List<Slot> generateSlots(Long scheduleId);

    void deleteByScheduleId(Long scheduleId);
}
