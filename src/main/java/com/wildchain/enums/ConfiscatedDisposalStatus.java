package com.wildchain.enums;

public enum ConfiscatedDisposalStatus {
    PENDING("待处置"),
    PROCESSING("处置中"),
    COMPLETED("已处置");

    private final String description;

    ConfiscatedDisposalStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
