package com.example.springhospital.controller;

import com.example.springhospital.common.ApiResponse;
import com.example.springhospital.service.HospitalBootstrapService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/init")
public class InitController {

    private final HospitalBootstrapService bootstrapService;

    public InitController(HospitalBootstrapService bootstrapService) {
        this.bootstrapService = bootstrapService;
    }

    @PostMapping("/demo")
    public ApiResponse<String> initDemoData() {
        bootstrapService.initDemoData();
        return ApiResponse.success("初始化完成", "demo-data-ready");
    }
}
