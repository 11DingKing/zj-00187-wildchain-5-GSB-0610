package com.wildchain.enums;

public enum ConfiscatedDisposalMethod {
    TURNED_OVER_TO_TREASURY("上缴国库"),
    TRANSFERRED_FOR_AUCTION("移送拍卖"),
    DESTROYED("依法销毁"),
    TRANSFERRED_TO_AGENCY("移交相关部门"),
    RETURNED_TO_OWNER("返还权利人"),
    OTHER("其他");

    private final String description;

    ConfiscatedDisposalMethod(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
