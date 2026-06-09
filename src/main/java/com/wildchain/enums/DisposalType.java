package com.wildchain.enums;

public enum DisposalType {
    SEIZED("扣押"),
    RELEASED("放生"),
    DEAD("死亡"),
    CONFISCATED("没收"),
    TRANSFERRED_FOR_IDENTIFICATION("移交鉴定"),
    OTHER("其他");

    private final String description;

    DisposalType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean isAliveType() {
        return this == SEIZED || this == RELEASED || this == TRANSFERRED_FOR_IDENTIFICATION;
    }

    public boolean isDeadType() {
        return this == DEAD;
    }
}
