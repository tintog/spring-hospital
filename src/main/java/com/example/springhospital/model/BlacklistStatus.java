package com.example.springhospital.model;

public enum BlacklistStatus {
    ACTIVE("ACTIVE", "已拉黑"),
    INACTIVE("INACTIVE", "正常");

    private final String code;
    private final String label;

    BlacklistStatus(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static BlacklistStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (BlacklistStatus status : values()) {
            if (status.code.equalsIgnoreCase(code) || status.name().equalsIgnoreCase(code)) {
                return status;
            }
        }
        return null;
    }
}
