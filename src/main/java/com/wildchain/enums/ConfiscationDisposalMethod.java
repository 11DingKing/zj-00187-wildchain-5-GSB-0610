package com.wildchain.enums;

public enum ConfiscationDisposalMethod {
    TURN_OVER_TO_STATE_TREASURY("上缴国库"),
    TRANSFER_TO_AUCTION("移送拍卖"),
    LEGAL_DESTRUCTION("依法销毁"),
    TRANSFER_TO_RELATED_DEPARTMENT("移交相关部门"),
    RETURN_TO_OWNER("返还权利人");

    private final String description;

    ConfiscationDisposalMethod(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
