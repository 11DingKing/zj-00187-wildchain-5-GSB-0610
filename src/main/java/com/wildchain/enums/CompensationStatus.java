package com.wildchain.enums;

public enum CompensationStatus {
    UNDETERMINED("未确定"),
    PENDING("待赔偿"),
    PARTIAL("部分赔偿"),
    FULLY_PAID("已赔偿"),
    WAIVED("已减免");

    private final String description;

    CompensationStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
