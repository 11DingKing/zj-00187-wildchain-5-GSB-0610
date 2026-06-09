package com.wildchain.enums;

public enum NodeRole {
    HUNTING("猎捕"),
    ACQUISITION("收购"),
    TRANSPORTATION("运输"),
    ONLINE_SALES("网络销售");

    private final String description;

    NodeRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
