package com.example.springhospital.controller;

import com.example.springhospital.common.ApiResponse;
import com.example.springhospital.model.Slot;
import com.example.springhospital.service.SlotService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/slots")
public class SlotController {

    private final SlotService slotService;

    public SlotController(SlotService slotService) {
        this.slotService = slotService;
    }

    @GetMapping
    public ApiResponse<List<Slot>> list() {
        return ApiResponse.success(slotService.list());
    }

    @GetMapping("/schedule/{scheduleId}")
    public ApiResponse<List<Slot>> listByScheduleId(@PathVariable Long scheduleId) {
        return ApiResponse.success(slotService.listByScheduleId(scheduleId));
    }
}
