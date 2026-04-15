package com.example.springhospital.service;

import com.example.springhospital.dto.ScheduleListItemResponse;
import com.example.springhospital.dto.ScheduleRequest;
import com.example.springhospital.model.Schedule;

import java.util.List;

public interface ScheduleService {

    List<ScheduleListItemResponse> list();

    Schedule create(ScheduleRequest request);

    Schedule update(Long scheduleId, ScheduleRequest request);

    void delete(Long scheduleId);
}
