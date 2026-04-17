package com.example.springhospital.model;

public enum AppointmentStatus {
    WAIT_PAY("WAIT_PAY", "待支付"),
    WAIT_VISIT("WAIT_VISIT", "待就诊"),
    COMPLETED("COMPLETED", "已完成"),
    CANCELLED("CANCELLED", "已取消");

    private final String code;
    private final String label;

    AppointmentStatus(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static AppointmentStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (AppointmentStatus status : values()) {
            if (status.code.equalsIgnoreCase(code) || status.name().equalsIgnoreCase(code)) {
                return status;
            }
        }
        return null;
    }
}
