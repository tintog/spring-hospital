package com.example.springhospital.service;

import com.example.springhospital.dto.ScheduleRequest;
import com.example.springhospital.model.Schedule;

import java.util.List;

public interface ScheduleService {

    List<Schedule> list();

    Schedule create(ScheduleRequest request);

    void delete(Long scheduleId);
}
