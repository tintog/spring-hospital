package com.example.springhospital.model;

public enum CancelLogType {
    CANCEL("CANCEL", "取消预约");

    private final String code;
    private final String label;

    CancelLogType(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static CancelLogType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (CancelLogType type : values()) {
            if (type.code.equalsIgnoreCase(code) || type.name().equalsIgnoreCase(code)) {
                return type;
            }
        }
        return null;
    }
}
