package com.example.springhospital.service;

import com.example.springhospital.model.AppointmentStatus;

public final class AppointmentStatusMapper {

    private AppointmentStatusMapper() {
    }

    public static String label(AppointmentStatus status) {
        return status == null ? null : status.getLabel();
    }

    public static String code(AppointmentStatus status) {
        return status == null ? null : status.getCode();
    }
}
