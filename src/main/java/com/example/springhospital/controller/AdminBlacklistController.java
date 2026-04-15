package com.example.springhospital.controller;

import com.example.springhospital.common.ApiResponse;
import com.example.springhospital.model.BlacklistEntry;
import com.example.springhospital.service.BlacklistService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/blacklists")
public class AdminBlacklistController {

    private final BlacklistService blacklistService;

    public AdminBlacklistController(BlacklistService blacklistService) {
        this.blacklistService = blacklistService;
    }

    @GetMapping
    public ApiResponse<List<BlacklistEntry>> list() {
        return ApiResponse.success(blacklistService.list());
    }

    @PostMapping
    public ApiResponse<BlacklistEntry> blacklist(@RequestBody Map<String, Object> payload) {
        Long patientId = Long.valueOf(String.valueOf(payload.get("patientId")));
        String reason = payload.get("reason") == null ? "管理员拉黑" : String.valueOf(payload.get("reason"));
        return ApiResponse.success("拉黑成功", blacklistService.blacklist(patientId, reason));
    }

    @DeleteMapping("/{patientId}")
    public ApiResponse<String> unblacklist(@PathVariable Long patientId) {
        blacklistService.unblacklist(patientId);
        return ApiResponse.success("解除成功", "ok");
    }
}
