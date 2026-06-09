package com.wildchain.enums;

public enum ConfiscationDisposalStatus {
    PENDING("待处置"),
    IN_PROGRESS("处置中"),
    COMPLETED("已处置");

    private final String description;

    ConfiscationDisposalStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
