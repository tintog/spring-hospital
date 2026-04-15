package com.example.springhospital.controller;

import com.example.springhospital.common.ApiResponse;
import com.example.springhospital.dto.ScheduleListItemResponse;
import com.example.springhospital.dto.ScheduleRequest;
import com.example.springhospital.model.Schedule;
import com.example.springhospital.service.ScheduleService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/schedules")
public class AdminScheduleController {

    private final ScheduleService scheduleService;

    public AdminScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping
    public ApiResponse<List<ScheduleListItemResponse>> list() {
        return ApiResponse.success(scheduleService.list());
    }

    @PostMapping
    public ApiResponse<Schedule> create(@RequestBody ScheduleRequest request) {
        return ApiResponse.success("创建成功", scheduleService.create(request));
    }

    @PutMapping("/{scheduleId}")
    public ApiResponse<Schedule> update(@PathVariable Long scheduleId, @RequestBody ScheduleRequest request) {
        return ApiResponse.success("更新成功", scheduleService.update(scheduleId, request));
    }

    @DeleteMapping("/{scheduleId}")
    public ApiResponse<String> delete(@PathVariable Long scheduleId) {
        scheduleService.delete(scheduleId);
        return ApiResponse.success("删除成功", "ok");
    }
}
