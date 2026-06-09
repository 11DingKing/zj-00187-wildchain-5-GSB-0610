package com.wildchain.enums;

public enum CaseStatus {
    UNDER_INVESTIGATION("侦查中"),
    PROSECUTING("审查起诉"),
    ON_TRIAL("审理中"),
    CLOSED("已结案");

    private final String description;

    CaseStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
