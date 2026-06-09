package com.wildchain.enums;

public enum ConfiscatedItemCategory {
    ILLICIT_FUNDS("赃款"),
    STOLEN_GOODS("赃物"),
    CRIME_TOOL("作案工具"),
    WILDLIFE_PRODUCT("野生动物制品"),
    OTHER("其他");

    private final String description;

    ConfiscatedItemCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
