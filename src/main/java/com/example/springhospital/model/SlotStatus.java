package com.example.springhospital.model;

public enum SlotStatus {
    AVAILABLE(0, "可用"),
    LOCKED(1, "锁定"),
    BOOKED(2, "已约");

    private final int code;
    private final String label;

    SlotStatus(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static SlotStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (SlotStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }
}
