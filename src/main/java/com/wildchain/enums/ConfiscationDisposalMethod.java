package com.wildchain.enums;

public enum ConfiscationDisposalMethod {
    TURNED_OVER_TO_STATE_TREASURY("上缴国库"),
    TRANSFERRED_FOR_AUCTION("移送拍卖"),
    LEGALLY_DESTROYED("依法销毁"),
    TRANSFERRED_TO_DEPARTMENT("移交相关部门"),
    RETURNED_TO_OWNER("返还权利人");

    private final String description;

    ConfiscationDisposalMethod(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
