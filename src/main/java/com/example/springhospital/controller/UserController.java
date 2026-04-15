package com.example.springhospital.controller;

import com.example.springhospital.common.ApiResponse;
import com.example.springhospital.security.MockAuthContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @GetMapping("/current")
    public ApiResponse<Map<String, Object>> currentUser() {
        Long userId = MockAuthContext.getCurrentUserId();
        if (userId == null) {
            return ApiResponse.fail(401, "未登录或缺少用户标识");
        }
        return ApiResponse.success(Map.of("userId", userId));
    }
}
