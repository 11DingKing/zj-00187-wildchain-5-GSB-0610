package com.wildchain.dto;

import com.wildchain.enums.CompensationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class EcologicalCompensationDTO {

    private Long id;

    private Long caseId;

    @NotBlank(message = "损害描述不能为空")
    private String damageDescription;

    @NotNull(message = "损害评估金额不能为空")
    private BigDecimal assessedDamageAmount;

    private String assessmentBasis;

    private String restorationPlan;

    private String restorationMethod;

    private LocalDate restorationDeadline;

    private BigDecimal requiredCompensationAmount;

    private BigDecimal paidCompensationAmount;

    @NotNull(message = "赔偿状态不能为空")
    private CompensationStatus status;

    private String statusDescription;

    private LocalDate lastPaymentDate;

    private String supervisionUnit;

    private String restorationProgress;

    private String remark;

    private BigDecimal remainingAmount;
}
