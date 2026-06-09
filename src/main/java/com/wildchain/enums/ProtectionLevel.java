package com.wildchain.enums;

public enum ProtectionLevel {
    NATIONAL_LEVEL_1("国家一级保护动物"),
    NATIONAL_LEVEL_2("国家二级保护动物"),
    PROTECTED_TERRITORY("三有保护动物"),
    NON_PROTECTED("非保护动物");

    private final String description;

    ProtectionLevel(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
