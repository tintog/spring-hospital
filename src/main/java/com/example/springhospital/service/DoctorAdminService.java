package com.example.springhospital.service;

import com.example.springhospital.dto.DoctorListItemResponse;
import com.example.springhospital.dto.DoctorRequest;
import com.example.springhospital.model.Doctor;

import java.util.List;

public interface DoctorAdminService {

    List<DoctorListItemResponse> list();

    Doctor create(DoctorRequest request);

    Doctor update(Long doctorId, DoctorRequest request);

    void delete(Long doctorId);
}
