package com.wildchain.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class StatisticsDTO {

    private SpeciesStatistics speciesStatistics;

    private ChainNodeStatistics chainNodeStatistics;

    private OnlinePlatformStatistics onlinePlatformStatistics;

    private CompensationStatistics compensationStatistics;

    private ConfiscationStatistics confiscationStatistics;

    @Data
    public static class SpeciesStatistics {
        private List<SpeciesCount> speciesCounts;
        private Map<String, Long> protectionLevelCounts;
        private Map<String, Long> disposalTypeCounts;
        private Integer totalCases;
        private Integer totalSpeciesQuantity;
        private List<SpeciesDisposalDistribution> speciesDisposalDistributions;
        private Long unbalancedSpeciesCount;
    }

    @Data
    public static class SpeciesCount {
        private String speciesName;
        private Long totalQuantity;
    }

    @Data
    public static class SpeciesDisposalDistribution {
        private String speciesName;
        private Long totalSeizedQuantity;
        private Long totalQuantity;
        private Long aliveQuantity;
        private Long deadQuantity;
        private Long seizedQuantity;
        private Long releasedQuantity;
        private Long confiscatedQuantity;
        private Long transferredQuantity;
        private Long otherQuantity;
        private Long unaccountedQuantity;
        private Boolean quantityBalanced;
        private String balanceStatus;
        private Map<String, Long> disposalTypeBreakdown;
    }

    @Data
    public static class ChainNodeStatistics {
        private Map<String, Long> roleCounts;
        private Map<String, Long> rolePersonCounts;
        private Integer totalPersons;
        private Integer totalNodes;
    }

    @Data
    public static class OnlinePlatformStatistics {
        private Map<String, Long> platformCounts;
        private Integer totalSalesNodes;
    }

    @Data
    public static class CompensationStatistics {
        private Map<String, CompensationStatusDetail> statusDetails;
        private BigDecimal totalRequiredAmount;
        private BigDecimal totalPaidAmount;
        private BigDecimal totalRemainingAmount;
        private Integer totalCompensationCases;
    }

    @Data
    public static class CompensationStatusDetail {
        private Long caseCount;
        private BigDecimal totalRequired;
        private BigDecimal totalPaid;
    }

    @Data
    public static class ConfiscationStatistics {
        private Integer totalItems;
        private BigDecimal totalEstimatedValue;
        private Map<String, ConfiscationStatusDetail> statusDetails;
        private Map<String, ConfiscationMethodDetail> methodDetails;
        private Map<String, ConfiscationCategoryDetail> categoryDetails;
        private List<ConfiscationMethodStatusDetail> methodStatusDetails;
    }

    @Data
    public static class ConfiscationStatusDetail {
        private Long itemCount;
        private BigDecimal totalEstimatedValue;
    }

    @Data
    public static class ConfiscationMethodDetail {
        private Long itemCount;
        private BigDecimal totalEstimatedValue;
    }

    @Data
    public static class ConfiscationCategoryDetail {
        private Long itemCount;
        private BigDecimal totalEstimatedValue;
    }

    @Data
    public static class ConfiscationMethodStatusDetail {
        private String method;
        private String status;
        private Long itemCount;
        private BigDecimal totalEstimatedValue;
    }
}
