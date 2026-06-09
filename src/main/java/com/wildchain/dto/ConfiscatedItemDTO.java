package com.wildchain.dto;

import com.wildchain.enums.ConfiscatedDisposalMethod;
import com.wildchain.enums.ConfiscatedDisposalStatus;
import com.wildchain.enums.ConfiscatedItemCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ConfiscatedItemDTO {

    private Long id;

    private Long caseId;

    @NotBlank(message = "物项名称不能为空")
    private String itemName;

    @NotNull(message = "物项类别不能为空")
    private ConfiscatedItemCategory category;

    private String categoryDescription;

    @NotNull(message = "估值金额不能为空")
    private BigDecimal estimatedValue;

    @NotNull(message = "数量不能为空")
    private BigDecimal quantity;

    @NotBlank(message = "数量单位不能为空")
    private String unit;

    @NotNull(message = "查扣时间不能为空")
    private LocalDate seizureDate;

    private ConfiscatedDisposalMethod disposalMethod;

    private String disposalMethodDescription;

    @NotNull(message = "处置状态不能为空")
    private ConfiscatedDisposalStatus disposalStatus;

    private String disposalStatusDescription;

    private LocalDate disposalDate;

    private String handler;

    private String receivingUnit;

    private String voucherNumber;

    private String disposalRemark;

    private String remark;
}
