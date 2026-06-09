package com.wildchain.enums;

public enum ConfiscatedItemCategory {
    ILLEGAL_PROCEEDS("赃款"),
    STOLEN_GOODS("赃物"),
    CRIMINAL_TOOL("作案工具"),
    WILDLIFE_PRODUCTS("野生动物制品");

    private final String description;

    ConfiscatedItemCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
