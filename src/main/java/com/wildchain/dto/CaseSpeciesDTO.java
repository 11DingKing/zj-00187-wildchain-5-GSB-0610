package com.wildchain.dto;

import com.wildchain.enums.ProtectionLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CaseSpeciesDTO {

    private Long id;

    private Long caseId;

    @NotBlank(message = "物种名称不能为空")
    private String speciesName;

    private String scientificName;

    @NotNull(message = "保护级别不能为空")
    private ProtectionLevel protectionLevel;

    @NotNull(message = "涉案数量不能为空")
    private Integer totalQuantity;

    @NotNull(message = "价值认定不能为空")
    private BigDecimal assessedValue;

    private String valueBasis;

    private List<SpeciesDisposalDTO> disposals;

    private String remark;

    private Integer disposedQuantity;

    private Integer aliveQuantity;

    private Integer deadQuantity;

    private Integer seizedQuantity;

    private Integer releasedQuantity;

    private Integer confiscatedQuantity;

    private Integer transferredQuantity;

    private Integer otherQuantity;

    private Integer unaccountedQuantity;

    private Boolean quantityBalanced;

    private String balanceStatus;

    private Boolean hasAbnormality;

    private String abnormalityDescription;
}
