package com.wildchain.util;

import com.wildchain.dto.*;
import com.wildchain.entity.*;
import com.wildchain.enums.NodeRole;

import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

public class DTOConverter {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static CaseInfoDTO toDTO(CaseInfo entity) {
        if (entity == null) return null;
        CaseInfoDTO dto = new CaseInfoDTO();
        dto.setId(entity.getId());
        dto.setCaseNumber(entity.getCaseNumber());
        dto.setCaseName(entity.getCaseName());
        dto.setCaseDescription(entity.getCaseDescription());
        dto.setFilingDate(entity.getFilingDate());
        dto.setClosingDate(entity.getClosingDate());
        dto.setStatus(entity.getStatus());
        dto.setHandlingUnit(entity.getHandlingUnit());
        dto.setCaseHandler(entity.getCaseHandler());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        if (entity.getSpeciesList() != null) {
            dto.setSpeciesList(entity.getSpeciesList().stream()
                    .map(DTOConverter::toDTO)
                    .collect(Collectors.toList()));
        }
        if (entity.getPersons() != null) {
            dto.setPersons(entity.getPersons().stream()
                    .map(DTOConverter::toDTO)
                    .collect(Collectors.toList()));
        }
        if (entity.getChainNodes() != null) {
            dto.setChainNodes(entity.getChainNodes().stream()
                    .map(DTOConverter::toDTO)
                    .collect(Collectors.toList()));
        }
        dto.setEcologicalCompensation(toDTO(entity.getEcologicalCompensation()));
        return dto;
    }

    public static CaseInfo toEntity(CaseInfoDTO dto) {
        if (dto == null) return null;
        CaseInfo entity = new CaseInfo();
        entity.setId(dto.getId());
        entity.setCaseNumber(dto.getCaseNumber());
        entity.setCaseName(dto.getCaseName());
        entity.setCaseDescription(dto.getCaseDescription());
        entity.setFilingDate(dto.getFilingDate());
        entity.setClosingDate(dto.getClosingDate());
        entity.setStatus(dto.getStatus());
        entity.setHandlingUnit(dto.getHandlingUnit());
        entity.setCaseHandler(dto.getCaseHandler());
        return entity;
    }

    public static CaseSpeciesDTO toDTO(CaseSpecies entity) {
        if (entity == null) return null;
        CaseSpeciesDTO dto = new CaseSpeciesDTO();
        dto.setId(entity.getId());
        dto.setCaseId(entity.getCaseInfo() != null ? entity.getCaseInfo().getId() : null);
        dto.setSpeciesName(entity.getSpeciesName());
        dto.setScientificName(entity.getScientificName());
        dto.setProtectionLevel(entity.getProtectionLevel());
        dto.setTotalQuantity(entity.getTotalQuantity());
        dto.setAssessedValue(entity.getAssessedValue());
        dto.setValueBasis(entity.getValueBasis());
        dto.setRemark(entity.getRemark());
        dto.setDisposedQuantity(entity.getDisposedQuantity());
        dto.setAliveQuantity(entity.getAliveQuantity());
        dto.setDeadQuantity(entity.getDeadQuantity());
        dto.setSeizedQuantity(entity.getSeizedQuantity());
        dto.setReleasedQuantity(entity.getReleasedQuantity());
        dto.setConfiscatedQuantity(entity.getConfiscatedQuantity());
        dto.setTransferredQuantity(entity.getTransferredQuantity());
        dto.setOtherQuantity(entity.getOtherQuantity());
        dto.setUnaccountedQuantity(entity.getUnaccountedQuantity());
        dto.setQuantityBalanced(entity.isQuantityBalanced());
        dto.setBalanceStatus(entity.getBalanceStatus());
        dto.setHasAbnormality(entity.hasAbnormality());
        dto.setAbnormalityDescription(entity.getAbnormalityDescription());
        if (entity.getDisposals() != null) {
            dto.setDisposals(entity.getDisposals().stream()
                    .map(DTOConverter::toDTO)
                    .collect(Collectors.toList()));
        }
        return dto;
    }

    public static CaseSpecies toEntity(CaseSpeciesDTO dto) {
        if (dto == null) return null;
        CaseSpecies entity = new CaseSpecies();
        entity.setId(dto.getId());
        entity.setSpeciesName(dto.getSpeciesName());
        entity.setScientificName(dto.getScientificName());
        entity.setProtectionLevel(dto.getProtectionLevel());
        entity.setTotalQuantity(dto.getTotalQuantity());
        entity.setAssessedValue(dto.getAssessedValue());
        entity.setValueBasis(dto.getValueBasis());
        entity.setRemark(dto.getRemark());
        return entity;
    }

    public static SpeciesDisposalDTO toDTO(SpeciesDisposal entity) {
        if (entity == null) return null;
        SpeciesDisposalDTO dto = new SpeciesDisposalDTO();
        dto.setId(entity.getId());
        dto.setSpeciesId(entity.getCaseSpecies() != null ? entity.getCaseSpecies().getId() : null);
        dto.setDisposalType(entity.getDisposalType());
        dto.setQuantity(entity.getQuantity());
        dto.setDisposalDate(entity.getDisposalDate());
        dto.setDisposalLocation(entity.getDisposalLocation());
        dto.setReleaseDate(entity.getReleaseDate());
        dto.setHandler(entity.getHandler());
        dto.setVoucherNumber(entity.getVoucherNumber());
        dto.setDeathReason(entity.getDeathReason());
        dto.setReceivingUnit(entity.getReceivingUnit());
        dto.setRemark(entity.getRemark());
        return dto;
    }

    public static SpeciesDisposal toEntity(SpeciesDisposalDTO dto) {
        if (dto == null) return null;
        SpeciesDisposal entity = new SpeciesDisposal();
        entity.setId(dto.getId());
        entity.setDisposalType(dto.getDisposalType());
        entity.setQuantity(dto.getQuantity());
        entity.setDisposalDate(dto.getDisposalDate());
        entity.setDisposalLocation(dto.getDisposalLocation());
        entity.setReleaseDate(dto.getReleaseDate());
        entity.setHandler(dto.getHandler());
        entity.setVoucherNumber(dto.getVoucherNumber());
        entity.setDeathReason(dto.getDeathReason());
        entity.setReceivingUnit(dto.getReceivingUnit());
        entity.setRemark(dto.getRemark());
        return entity;
    }

    public static PersonDTO toDTO(Person entity) {
        if (entity == null) return null;
        PersonDTO dto = new PersonDTO();
        dto.setId(entity.getId());
        dto.setCaseId(entity.getCaseInfo() != null ? entity.getCaseInfo().getId() : null);
        dto.setName(entity.getName());
        dto.setIdNumber(entity.getIdNumber());
        dto.setGender(entity.getGender());
        dto.setBirthDate(entity.getBirthDate());
        dto.setAddress(entity.getAddress());
        dto.setPhone(entity.getPhone());
        dto.setCriminalRecord(entity.getCriminalRecord());
        dto.setRemark(entity.getRemark());
        return dto;
    }

    public static Person toEntity(PersonDTO dto) {
        if (dto == null) return null;
        Person entity = new Person();
        entity.setId(dto.getId());
        entity.setName(dto.getName());
        entity.setIdNumber(dto.getIdNumber());
        entity.setGender(dto.getGender());
        entity.setBirthDate(dto.getBirthDate());
        entity.setAddress(dto.getAddress());
        entity.setPhone(dto.getPhone());
        entity.setCriminalRecord(dto.getCriminalRecord());
        entity.setRemark(dto.getRemark());
        return entity;
    }

    public static ChainNodeDTO toDTO(ChainNode entity) {
        if (entity == null) return null;
        ChainNodeDTO dto = new ChainNodeDTO();
        dto.setId(entity.getId());
        dto.setCaseId(entity.getCaseInfo() != null ? entity.getCaseInfo().getId() : null);
        dto.setPersonId(entity.getPerson() != null ? entity.getPerson().getId() : null);
        dto.setPersonName(entity.getPerson() != null ? entity.getPerson().getName() : null);
        dto.setRole(entity.getRole());
        dto.setRoleDescription(entity.getRole().getDescription());
        dto.setActionTime(entity.getActionTime());
        dto.setActionLocation(entity.getActionLocation());
        dto.setActionDescription(entity.getActionDescription());
        dto.setOnlinePlatform(entity.getOnlinePlatform());
        dto.setOnlineStoreName(entity.getOnlineStoreName());
        dto.setTransactionDetails(entity.getTransactionDetails());
        dto.setRemark(entity.getRemark());
        dto.setSentencingSuggestion(toDTO(entity.getSentencingSuggestion()));
        if (entity.getUpstreamNodes() != null) {
            dto.setUpstreamNodeIds(entity.getUpstreamNodes().stream()
                    .map(ChainNode::getId)
                    .collect(Collectors.toList()));
            dto.setUpstreamNodeNames(entity.getUpstreamNodes().stream()
                    .map(n -> n.getPerson() != null ? n.getPerson().getName() : "未知")
                    .collect(Collectors.toList()));
        }
        if (entity.getDownstreamNodes() != null) {
            dto.setDownstreamNodeIds(entity.getDownstreamNodes().stream()
                    .map(ChainNode::getId)
                    .collect(Collectors.toList()));
            dto.setDownstreamNodeNames(entity.getDownstreamNodes().stream()
                    .map(n -> n.getPerson() != null ? n.getPerson().getName() : "未知")
                    .collect(Collectors.toList()));
        }
        return dto;
    }

    public static ChainNode toEntity(ChainNodeDTO dto) {
        if (dto == null) return null;
        ChainNode entity = new ChainNode();
        entity.setId(dto.getId());
        entity.setRole(dto.getRole());
        entity.setActionTime(dto.getActionTime());
        entity.setActionLocation(dto.getActionLocation());
        entity.setActionDescription(dto.getActionDescription());
        entity.setOnlinePlatform(dto.getOnlinePlatform());
        entity.setOnlineStoreName(dto.getOnlineStoreName());
        entity.setTransactionDetails(dto.getTransactionDetails());
        entity.setRemark(dto.getRemark());
        return entity;
    }

    public static SentencingSuggestionDTO toDTO(SentencingSuggestion entity) {
        if (entity == null) return null;
        SentencingSuggestionDTO dto = new SentencingSuggestionDTO();
        dto.setId(entity.getId());
        dto.setNodeId(entity.getChainNode() != null ? entity.getChainNode().getId() : null);
        dto.setCharges(entity.getCharges());
        dto.setLegalBasis(entity.getLegalBasis());
        dto.setAggravatingFactors(entity.getAggravatingFactors());
        dto.setMitigatingFactors(entity.getMitigatingFactors());
        dto.setSuggestedFine(entity.getSuggestedFine());
        dto.setSuggestedPrisonTermMonths(entity.getSuggestedPrisonTermMonths());
        dto.setSentencingRecommendation(entity.getSentencingRecommendation());
        dto.setRemark(entity.getRemark());
        return dto;
    }

    public static SentencingSuggestion toEntity(SentencingSuggestionDTO dto) {
        if (dto == null) return null;
        SentencingSuggestion entity = new SentencingSuggestion();
        entity.setId(dto.getId());
        entity.setCharges(dto.getCharges());
        entity.setLegalBasis(dto.getLegalBasis());
        entity.setAggravatingFactors(dto.getAggravatingFactors());
        entity.setMitigatingFactors(dto.getMitigatingFactors());
        entity.setSuggestedFine(dto.getSuggestedFine());
        entity.setSuggestedPrisonTermMonths(dto.getSuggestedPrisonTermMonths());
        entity.setSentencingRecommendation(dto.getSentencingRecommendation());
        entity.setRemark(dto.getRemark());
        return entity;
    }

    public static EcologicalCompensationDTO toDTO(EcologicalCompensation entity) {
        if (entity == null) return null;
        EcologicalCompensationDTO dto = new EcologicalCompensationDTO();
        dto.setId(entity.getId());
        dto.setCaseId(entity.getCaseInfo() != null ? entity.getCaseInfo().getId() : null);
        dto.setDamageDescription(entity.getDamageDescription());
        dto.setAssessedDamageAmount(entity.getAssessedDamageAmount());
        dto.setAssessmentBasis(entity.getAssessmentBasis());
        dto.setRestorationPlan(entity.getRestorationPlan());
        dto.setRestorationMethod(entity.getRestorationMethod());
        dto.setRestorationDeadline(entity.getRestorationDeadline());
        dto.setRequiredCompensationAmount(entity.getRequiredCompensationAmount());
        dto.setPaidCompensationAmount(entity.getPaidCompensationAmount());
        dto.setStatus(entity.getStatus());
        dto.setStatusDescription(entity.getStatus().getDescription());
        dto.setLastPaymentDate(entity.getLastPaymentDate());
        dto.setSupervisionUnit(entity.getSupervisionUnit());
        dto.setRestorationProgress(entity.getRestorationProgress());
        dto.setRemark(entity.getRemark());
        dto.setRemainingAmount(entity.getRemainingAmount());
        return dto;
    }

    public static EcologicalCompensation toEntity(EcologicalCompensationDTO dto) {
        if (dto == null) return null;
        EcologicalCompensation entity = new EcologicalCompensation();
        entity.setId(dto.getId());
        entity.setDamageDescription(dto.getDamageDescription());
        entity.setAssessedDamageAmount(dto.getAssessedDamageAmount());
        entity.setAssessmentBasis(dto.getAssessmentBasis());
        entity.setRestorationPlan(dto.getRestorationPlan());
        entity.setRestorationMethod(dto.getRestorationMethod());
        entity.setRestorationDeadline(dto.getRestorationDeadline());
        entity.setRequiredCompensationAmount(dto.getRequiredCompensationAmount());
        entity.setPaidCompensationAmount(dto.getPaidCompensationAmount());
        entity.setStatus(dto.getStatus());
        entity.setLastPaymentDate(dto.getLastPaymentDate());
        entity.setSupervisionUnit(dto.getSupervisionUnit());
        entity.setRestorationProgress(dto.getRestorationProgress());
        entity.setRemark(dto.getRemark());
        return entity;
    }

    public static ConfiscatedItemDTO toDTO(com.wildchain.entity.ConfiscatedItem entity) {
        if (entity == null) return null;
        ConfiscatedItemDTO dto = new ConfiscatedItemDTO();
        dto.setId(entity.getId());
        dto.setCaseId(entity.getCaseInfo() != null ? entity.getCaseInfo().getId() : null);
        dto.setItemName(entity.getItemName());
        dto.setCategory(entity.getCategory());
        dto.setCategoryDescription(entity.getCategory() != null ? entity.getCategory().getDescription() : null);
        dto.setEstimatedValue(entity.getEstimatedValue());
        dto.setQuantity(entity.getQuantity());
        dto.setUnit(entity.getUnit());
        dto.setSeizureDate(entity.getSeizureDate());
        dto.setDisposalMethod(entity.getDisposalMethod());
        dto.setDisposalMethodDescription(entity.getDisposalMethod() != null ? entity.getDisposalMethod().getDescription() : null);
        dto.setDisposalStatus(entity.getDisposalStatus());
        dto.setDisposalStatusDescription(entity.getDisposalStatus() != null ? entity.getDisposalStatus().getDescription() : null);
        dto.setDisposalDate(entity.getDisposalDate());
        dto.setHandler(entity.getHandler());
        dto.setReceivingUnit(entity.getReceivingUnit());
        dto.setVoucherNumber(entity.getVoucherNumber());
        dto.setDisposalRemark(entity.getDisposalRemark());
        dto.setRemark(entity.getRemark());
        return dto;
    }

    public static com.wildchain.entity.ConfiscatedItem toEntity(ConfiscatedItemDTO dto) {
        if (dto == null) return null;
        com.wildchain.entity.ConfiscatedItem entity = new com.wildchain.entity.ConfiscatedItem();
        entity.setId(dto.getId());
        entity.setItemName(dto.getItemName());
        entity.setCategory(dto.getCategory());
        entity.setEstimatedValue(dto.getEstimatedValue());
        entity.setQuantity(dto.getQuantity());
        entity.setUnit(dto.getUnit());
        entity.setSeizureDate(dto.getSeizureDate());
        entity.setDisposalMethod(dto.getDisposalMethod());
        entity.setDisposalStatus(dto.getDisposalStatus());
        entity.setDisposalDate(dto.getDisposalDate());
        entity.setHandler(dto.getHandler());
        entity.setReceivingUnit(dto.getReceivingUnit());
        entity.setVoucherNumber(dto.getVoucherNumber());
        entity.setDisposalRemark(dto.getDisposalRemark());
        entity.setRemark(dto.getRemark());
        return entity;
    }

    public static ChainVisualizationDTO.Node toVisualizationNode(ChainNode entity, int x, int y) {
        return toVisualizationNode(entity, x, y, false);
    }

    public static ChainVisualizationDTO.Node toVisualizationNode(ChainNode entity, int x, int y, boolean isBreakpoint) {
        ChainVisualizationDTO.Node node = new ChainVisualizationDTO.Node();
        node.setId(entity.getId());
        node.setName(entity.getPerson() != null ? entity.getPerson().getName() : "未知");
        node.setRole(entity.getRole().name());
        node.setRoleDescription(entity.getRole().getDescription());
        node.setActionTime(entity.getActionTime() != null ? entity.getActionTime().format(DATETIME_FORMATTER) : null);
        node.setActionLocation(entity.getActionLocation());
        node.setX(x);
        node.setY(y);
        node.setIsBreakpoint(isBreakpoint);
        return node;
    }

    public static int getNodeXPosition(NodeRole role) {
        return switch (role) {
            case HUNTING -> 100;
            case ACQUISITION -> 300;
            case TRANSPORTATION -> 500;
            case ONLINE_SALES -> 700;
        };
    }
}
