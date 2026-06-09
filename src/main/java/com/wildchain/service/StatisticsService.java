package com.wildchain.service;

import com.wildchain.dto.StatisticsDTO;
import com.wildchain.entity.CaseInfo;
import com.wildchain.entity.CaseSpecies;
import com.wildchain.entity.ChainNode;
import com.wildchain.enums.CompensationStatus;
import com.wildchain.enums.ConfiscatedDisposalMethod;
import com.wildchain.enums.ConfiscatedDisposalStatus;
import com.wildchain.enums.ConfiscatedItemCategory;
import com.wildchain.enums.DisposalType;
import com.wildchain.enums.NodeRole;
import com.wildchain.enums.ProtectionLevel;
import com.wildchain.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private CaseSpeciesRepository caseSpeciesRepository;

    @Autowired
    private ChainNodeRepository chainNodeRepository;

    @Autowired
    private SpeciesDisposalRepository speciesDisposalRepository;

    @Autowired
    private EcologicalCompensationRepository compensationRepository;

    @Autowired
    private ConfiscatedItemRepository confiscatedItemRepository;

    public StatisticsDTO getOverallStatistics() {
        StatisticsDTO dto = new StatisticsDTO();
        dto.setSpeciesStatistics(getSpeciesStatistics());
        dto.setChainNodeStatistics(getChainNodeStatistics());
        dto.setOnlinePlatformStatistics(getOnlinePlatformStatistics());
        dto.setCompensationStatistics(getCompensationStatistics());
        dto.setConfiscatedItemStatistics(getConfiscatedItemStatistics());
        return dto;
    }

    public StatisticsDTO.SpeciesStatistics getSpeciesStatistics() {
        StatisticsDTO.SpeciesStatistics stats = new StatisticsDTO.SpeciesStatistics();

        List<Object[]> speciesCountsRaw = caseSpeciesRepository.countTotalBySpecies();
        List<StatisticsDTO.SpeciesCount> speciesCounts = new ArrayList<>();
        int totalQuantity = 0;
        Map<String, Long> totalQuantityMap = new HashMap<>();
        for (Object[] row : speciesCountsRaw) {
            StatisticsDTO.SpeciesCount count = new StatisticsDTO.SpeciesCount();
            String speciesName = (String) row[0];
            Long qty = (Long) row[1];
            count.setSpeciesName(speciesName);
            count.setTotalQuantity(qty);
            speciesCounts.add(count);
            totalQuantity += qty.intValue();
            totalQuantityMap.put(speciesName, qty);
        }
        stats.setSpeciesCounts(speciesCounts);
        stats.setTotalSpeciesQuantity(totalQuantity);

        List<Object[]> protectionLevelCountsRaw = caseSpeciesRepository.countTotalByProtectionLevel();
        Map<String, Long> protectionLevelCounts = new HashMap<>();
        for (Object[] row : protectionLevelCountsRaw) {
            ProtectionLevel level = (ProtectionLevel) row[0];
            Long count = (Long) row[1];
            protectionLevelCounts.put(level.getDescription(), count);
        }
        stats.setProtectionLevelCounts(protectionLevelCounts);

        List<Object[]> disposalCountsRaw = speciesDisposalRepository.countByDisposalType();
        Map<String, Long> disposalTypeCounts = new HashMap<>();
        for (Object[] row : disposalCountsRaw) {
            DisposalType type = (DisposalType) row[0];
            Long count = (Long) row[1];
            disposalTypeCounts.put(type.getDescription(), count);
        }
        stats.setDisposalTypeCounts(disposalTypeCounts);

        stats.setTotalCases((int) caseInfoRepository.count());

        List<StatisticsDTO.SpeciesDisposalDistribution> distributions = getSpeciesDisposalDistributions(totalQuantityMap);
        stats.setSpeciesDisposalDistributions(distributions);

        Long unbalancedCount = speciesDisposalRepository.countUnbalancedSpecies();
        stats.setUnbalancedSpeciesCount(unbalancedCount != null ? unbalancedCount : 0L);

        return stats;
    }

    private List<StatisticsDTO.SpeciesDisposalDistribution> getSpeciesDisposalDistributions(Map<String, Long> totalQuantityMap) {
        List<Object[]> speciesDisposalRaw = speciesDisposalRepository.countQuantityBySpeciesAndDisposalType();
        Map<String, StatisticsDTO.SpeciesDisposalDistribution> distributionMap = new LinkedHashMap<>();

        for (String speciesName : totalQuantityMap.keySet()) {
            StatisticsDTO.SpeciesDisposalDistribution dist = new StatisticsDTO.SpeciesDisposalDistribution();
            dist.setSpeciesName(speciesName);
            dist.setTotalQuantity(totalQuantityMap.get(speciesName));
            dist.setSeizedQuantity(0L);
            dist.setReleasedQuantity(0L);
            dist.setDeadQuantity(0L);
            dist.setConfiscatedQuantity(0L);
            dist.setTransferredQuantity(0L);
            dist.setOtherQuantity(0L);
            dist.setAliveQuantity(0L);
            dist.setDisposalTypeBreakdown(new HashMap<>());
            distributionMap.put(speciesName, dist);
        }

        for (Object[] row : speciesDisposalRaw) {
            String speciesName = (String) row[0];
            DisposalType disposalType = (DisposalType) row[1];
            Long quantity = (Long) row[2];

            StatisticsDTO.SpeciesDisposalDistribution dist = distributionMap.get(speciesName);
            if (dist == null) {
                dist = new StatisticsDTO.SpeciesDisposalDistribution();
                dist.setSpeciesName(speciesName);
                dist.setTotalQuantity(0L);
                dist.setSeizedQuantity(0L);
                dist.setReleasedQuantity(0L);
                dist.setDeadQuantity(0L);
                dist.setConfiscatedQuantity(0L);
                dist.setTransferredQuantity(0L);
                dist.setOtherQuantity(0L);
                dist.setAliveQuantity(0L);
                dist.setDisposalTypeBreakdown(new HashMap<>());
                distributionMap.put(speciesName, dist);
            }

            dist.getDisposalTypeBreakdown().put(disposalType.getDescription(), quantity);

            switch (disposalType) {
                case SEIZED:
                    dist.setSeizedQuantity(dist.getSeizedQuantity() + quantity);
                    dist.setAliveQuantity(dist.getAliveQuantity() + quantity);
                    break;
                case RELEASED:
                    dist.setReleasedQuantity(dist.getReleasedQuantity() + quantity);
                    dist.setAliveQuantity(dist.getAliveQuantity() + quantity);
                    break;
                case DEAD:
                    dist.setDeadQuantity(dist.getDeadQuantity() + quantity);
                    break;
                case CONFISCATED:
                    dist.setConfiscatedQuantity(dist.getConfiscatedQuantity() + quantity);
                    break;
                case TRANSFERRED_FOR_IDENTIFICATION:
                    dist.setTransferredQuantity(dist.getTransferredQuantity() + quantity);
                    dist.setAliveQuantity(dist.getAliveQuantity() + quantity);
                    break;
                case OTHER:
                    dist.setOtherQuantity(dist.getOtherQuantity() + quantity);
                    break;
            }
        }

        for (StatisticsDTO.SpeciesDisposalDistribution dist : distributionMap.values()) {
            long totalDisposed = dist.getAliveQuantity() + dist.getDeadQuantity() +
                                dist.getConfiscatedQuantity() + dist.getOtherQuantity();
            long unaccounted = dist.getTotalQuantity() - totalDisposed;
            dist.setUnaccountedQuantity(unaccounted);
            dist.setQuantityBalanced(unaccounted == 0);
            dist.setTotalSeizedQuantity(dist.getTotalQuantity());

            if (unaccounted == 0) {
                dist.setBalanceStatus("已平账");
            } else if (unaccounted > 0) {
                dist.setBalanceStatus("待处置 " + unaccounted + " 只/条/头");
            } else {
                dist.setBalanceStatus("超登记 " + Math.abs(unaccounted) + " 只/条/头");
            }
        }

        return new ArrayList<>(distributionMap.values());
    }

    public StatisticsDTO.ChainNodeStatistics getChainNodeStatistics() {
        StatisticsDTO.ChainNodeStatistics stats = new StatisticsDTO.ChainNodeStatistics();

        List<Object[]> roleCountsRaw = chainNodeRepository.countByRole();
        Map<String, Long> roleCounts = new HashMap<>();
        int totalNodes = 0;
        for (Object[] row : roleCountsRaw) {
            NodeRole role = (NodeRole) row[0];
            Long count = (Long) row[1];
            roleCounts.put(role.getDescription(), count);
            totalNodes += count.intValue();
        }
        stats.setRoleCounts(roleCounts);
        stats.setTotalNodes(totalNodes);

        Map<NodeRole, Set<Long>> rolePersonIds = new HashMap<>();
        List<ChainNode> allNodes = chainNodeRepository.findAll();
        for (ChainNode node : allNodes) {
            NodeRole role = node.getRole();
            Long personId = node.getPerson().getId();
            rolePersonIds.computeIfAbsent(role, k -> new HashSet<>()).add(personId);
        }

        Map<String, Long> rolePersonCounts = new HashMap<>();
        for (Map.Entry<NodeRole, Set<Long>> entry : rolePersonIds.entrySet()) {
            rolePersonCounts.put(entry.getKey().getDescription(), (long) entry.getValue().size());
        }
        stats.setRolePersonCounts(rolePersonCounts);

        List<CaseInfo> allCases = caseInfoRepository.findAll();
        Set<Long> personIds = new HashSet<>();
        for (CaseInfo caseInfo : allCases) {
            caseInfo.getPersons().forEach(p -> personIds.add(p.getId()));
        }
        stats.setTotalPersons(personIds.size());

        return stats;
    }

    public StatisticsDTO.OnlinePlatformStatistics getOnlinePlatformStatistics() {
        StatisticsDTO.OnlinePlatformStatistics stats = new StatisticsDTO.OnlinePlatformStatistics();

        List<Object[]> platformCountsRaw = chainNodeRepository.countByOnlinePlatform();
        Map<String, Long> platformCounts = new LinkedHashMap<>();
        Map<String, String> normalizedToOriginal = new HashMap<>();
        int totalSalesNodes = 0;
        for (Object[] row : platformCountsRaw) {
            String platform = (String) row[0];
            Long count = (Long) row[1];
            String normalized = normalizePlatformName(platform);
            if (!normalizedToOriginal.containsKey(normalized)) {
                normalizedToOriginal.put(normalized, platform);
                platformCounts.put(platform, count);
            } else {
                String originalKey = normalizedToOriginal.get(normalized);
                platformCounts.put(originalKey, platformCounts.get(originalKey) + count);
            }
            totalSalesNodes += count.intValue();
        }
        stats.setPlatformCounts(platformCounts);
        stats.setTotalSalesNodes(totalSalesNodes);

        return stats;
    }

    private String normalizePlatformName(String platformName) {
        if (platformName == null) return null;
        return platformName.trim().toLowerCase().replaceAll("\\s+", "");
    }

    public StatisticsDTO.CompensationStatistics getCompensationStatistics() {
        StatisticsDTO.CompensationStatistics stats = new StatisticsDTO.CompensationStatistics();

        List<Object[]> compensationStatsRaw = compensationRepository.getCompensationStatistics();
        Map<String, StatisticsDTO.CompensationStatusDetail> statusDetails = new HashMap<>();

        BigDecimal totalRequired = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;

        for (Object[] row : compensationStatsRaw) {
            CompensationStatus status = (CompensationStatus) row[0];
            Long caseCount = (Long) row[1];
            BigDecimal requiredAmt = (BigDecimal) row[2];
            BigDecimal paidAmt = (BigDecimal) row[3];

            if (requiredAmt == null) requiredAmt = BigDecimal.ZERO;
            if (paidAmt == null) paidAmt = BigDecimal.ZERO;

            StatisticsDTO.CompensationStatusDetail detail = new StatisticsDTO.CompensationStatusDetail();
            detail.setCaseCount(caseCount);
            detail.setTotalRequired(requiredAmt);
            detail.setTotalPaid(paidAmt);

            statusDetails.put(status.getDescription(), detail);

            totalRequired = totalRequired.add(requiredAmt);
            totalPaid = totalPaid.add(paidAmt);
        }

        stats.setStatusDetails(statusDetails);
        stats.setTotalRequiredAmount(totalRequired);
        stats.setTotalPaidAmount(totalPaid);
        stats.setTotalRemainingAmount(totalRequired.subtract(totalPaid));
        stats.setTotalCompensationCases((int) compensationRepository.count());

        return stats;
    }

    public StatisticsDTO.ConfiscatedItemStatistics getConfiscatedItemStatistics() {
        StatisticsDTO.ConfiscatedItemStatistics stats = new StatisticsDTO.ConfiscatedItemStatistics();

        Map<String, StatisticsDTO.ConfiscatedSummaryDetail> categoryDetails = new LinkedHashMap<>();
        for (ConfiscatedItemCategory category : ConfiscatedItemCategory.values()) {
            StatisticsDTO.ConfiscatedSummaryDetail detail = new StatisticsDTO.ConfiscatedSummaryDetail();
            detail.setItemCount(0L);
            detail.setTotalAmount(BigDecimal.ZERO);
            categoryDetails.put(category.getDescription(), detail);
        }
        long totalItems = 0L;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Object[] row : confiscatedItemRepository.countByCategory()) {
            ConfiscatedItemCategory category = (ConfiscatedItemCategory) row[0];
            Long count = (Long) row[1];
            BigDecimal amount = (BigDecimal) row[2];
            if (amount == null) amount = BigDecimal.ZERO;

            StatisticsDTO.ConfiscatedSummaryDetail detail = categoryDetails.get(category.getDescription());
            detail.setItemCount(count);
            detail.setTotalAmount(amount);
            totalItems += count;
            totalAmount = totalAmount.add(amount);
        }
        stats.setCategoryDetails(categoryDetails);
        stats.setTotalItems((int) totalItems);
        stats.setTotalEstimatedValue(totalAmount);

        Map<String, StatisticsDTO.ConfiscatedSummaryDetail> methodDetails = new LinkedHashMap<>();
        for (ConfiscatedDisposalMethod method : ConfiscatedDisposalMethod.values()) {
            StatisticsDTO.ConfiscatedSummaryDetail detail = new StatisticsDTO.ConfiscatedSummaryDetail();
            detail.setItemCount(0L);
            detail.setTotalAmount(BigDecimal.ZERO);
            methodDetails.put(method.getDescription(), detail);
        }
        for (Object[] row : confiscatedItemRepository.countByDisposalMethod()) {
            ConfiscatedDisposalMethod method = (ConfiscatedDisposalMethod) row[0];
            Long count = (Long) row[1];
            BigDecimal amount = (BigDecimal) row[2];
            if (amount == null) amount = BigDecimal.ZERO;

            StatisticsDTO.ConfiscatedSummaryDetail detail = methodDetails.get(method.getDescription());
            detail.setItemCount(count);
            detail.setTotalAmount(amount);
        }
        stats.setDisposalMethodDetails(methodDetails);

        Map<String, StatisticsDTO.ConfiscatedSummaryDetail> statusDetails = new LinkedHashMap<>();
        for (ConfiscatedDisposalStatus status : ConfiscatedDisposalStatus.values()) {
            StatisticsDTO.ConfiscatedSummaryDetail detail = new StatisticsDTO.ConfiscatedSummaryDetail();
            detail.setItemCount(0L);
            detail.setTotalAmount(BigDecimal.ZERO);
            statusDetails.put(status.getDescription(), detail);
        }
        for (Object[] row : confiscatedItemRepository.countByDisposalStatus()) {
            ConfiscatedDisposalStatus status = (ConfiscatedDisposalStatus) row[0];
            Long count = (Long) row[1];
            BigDecimal amount = (BigDecimal) row[2];
            if (amount == null) amount = BigDecimal.ZERO;

            StatisticsDTO.ConfiscatedSummaryDetail detail = statusDetails.get(status.getDescription());
            detail.setItemCount(count);
            detail.setTotalAmount(amount);
        }
        stats.setDisposalStatusDetails(statusDetails);

        return stats;
    }
}
