package com.example.springhospital.service;

import com.example.springhospital.dto.LoginRequest;
import com.example.springhospital.dto.LoginResponse;
import com.example.springhospital.dto.RegisterRequest;

public interface UserService {

    LoginResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);
}
