package com.wildchain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class SentencingSuggestionDTO {

    private Long id;

    private Long nodeId;

    @NotBlank(message = "罪名不能为空")
    private String charges;

    private String legalBasis;

    private List<String> aggravatingFactors;

    private List<String> mitigatingFactors;

    private BigDecimal suggestedFine;

    private Integer suggestedPrisonTermMonths;

    private String sentencingRecommendation;

    private String remark;
}
