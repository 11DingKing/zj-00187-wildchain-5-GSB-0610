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

    @NotBlank(message = "物品名称不能为空")
    private String itemName;

    @NotNull(message = "物品类别不能为空")
    private ConfiscatedItemCategory category;

    private String categoryDescription;

    private BigDecimal assessedValue;

    private Integer quantity;

    private String quantityUnit;

    @NotNull(message = "查扣日期不能为空")
    private LocalDate seizureDate;

    private ConfiscatedDisposalMethod disposalMethod;

    private String disposalMethodDescription;

    @NotNull(message = "处置状态不能为空")
    private ConfiscatedDisposalStatus disposalStatus;

    private String disposalStatusDescription;

    private LocalDate disposalDate;

    private String handler;

    private String disposalRemark;

    private LocalDate createdAt;

    private LocalDate updatedAt;
}
