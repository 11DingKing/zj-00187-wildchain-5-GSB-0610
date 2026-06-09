package com.wildchain.service;

import com.wildchain.dto.CaseSpeciesDTO;
import com.wildchain.dto.SpeciesDisposalDTO;
import com.wildchain.entity.CaseInfo;
import com.wildchain.entity.CaseSpecies;
import com.wildchain.entity.SpeciesDisposal;
import com.wildchain.enums.DisposalType;
import com.wildchain.enums.ProtectionLevel;
import com.wildchain.repository.CaseInfoRepository;
import com.wildchain.repository.CaseSpeciesRepository;
import com.wildchain.repository.SpeciesDisposalRepository;
import com.wildchain.util.DTOConverter;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CaseSpeciesService {

    @Autowired
    private CaseSpeciesRepository caseSpeciesRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private SpeciesDisposalRepository speciesDisposalRepository;

    public List<CaseSpeciesDTO> findByCaseId(Long caseId) {
        return caseSpeciesRepository.findByCaseInfoId(caseId).stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    public CaseSpeciesDTO findById(Long id) {
        CaseSpecies species = caseSpeciesRepository.findByIdWithDisposals(id);
        if (species == null) {
            throw new EntityNotFoundException("物种记录不存在，ID: " + id);
        }
        return DTOConverter.toDTO(species);
    }

    public List<CaseSpeciesDTO> findByProtectionLevel(ProtectionLevel level) {
        return caseSpeciesRepository.findByProtectionLevel(level).stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CaseSpeciesDTO create(Long caseId, CaseSpeciesDTO dto) {
        CaseInfo caseInfo = caseInfoRepository.findById(caseId)
                .orElseThrow(() -> new EntityNotFoundException("案件不存在，ID: " + caseId));

        CaseSpecies species = DTOConverter.toEntity(dto);
        species.setCaseInfo(caseInfo);
        species = caseSpeciesRepository.save(species);

        if (dto.getDisposals() != null) {
            for (var disposalDto : dto.getDisposals()) {
                SpeciesDisposal disposal = DTOConverter.toEntity(disposalDto);
                disposal.setCaseSpecies(species);
                validateDisposal(species, disposal);
                speciesDisposalRepository.save(disposal);
            }
        }

        return DTOConverter.toDTO(species);
    }

    @Transactional
    public CaseSpeciesDTO update(Long id, CaseSpeciesDTO dto) {
        CaseSpecies existing = caseSpeciesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("物种记录不存在，ID: " + id));

        existing.setSpeciesName(dto.getSpeciesName());
        existing.setScientificName(dto.getScientificName());
        existing.setProtectionLevel(dto.getProtectionLevel());
        existing.setTotalQuantity(dto.getTotalQuantity());
        existing.setAssessedValue(dto.getAssessedValue());
        existing.setValueBasis(dto.getValueBasis());
        existing.setRemark(dto.getRemark());

        existing = caseSpeciesRepository.save(existing);
        return DTOConverter.toDTO(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!caseSpeciesRepository.existsById(id)) {
            throw new EntityNotFoundException("物种记录不存在，ID: " + id);
        }
        caseSpeciesRepository.deleteById(id);
    }

    @Transactional
    public SpeciesDisposalDTO addDisposal(Long speciesId, SpeciesDisposalDTO dto) {
        CaseSpecies species = caseSpeciesRepository.findByIdWithDisposals(speciesId);
        if (species == null) {
            throw new EntityNotFoundException("物种记录不存在，ID: " + speciesId);
        }

        SpeciesDisposal disposal = DTOConverter.toEntity(dto);
        disposal.setCaseSpecies(species);

        validateDisposal(species, disposal);

        disposal = speciesDisposalRepository.save(disposal);
        return DTOConverter.toDTO(disposal);
    }

    @Transactional
    public SpeciesDisposalDTO updateDisposal(Long disposalId, SpeciesDisposalDTO dto) {
        SpeciesDisposal existing = speciesDisposalRepository.findById(disposalId)
                .orElseThrow(() -> new EntityNotFoundException("处置记录不存在，ID: " + disposalId));

        CaseSpecies species = caseSpeciesRepository.findByIdWithDisposals(existing.getCaseSpecies().getId());

        existing.setDisposalType(dto.getDisposalType());
        existing.setQuantity(dto.getQuantity());
        existing.setDisposalDate(dto.getDisposalDate());
        existing.setDisposalLocation(dto.getDisposalLocation());
        existing.setReleaseDate(dto.getReleaseDate());
        existing.setHandler(dto.getHandler());
        existing.setVoucherNumber(dto.getVoucherNumber());
        existing.setDeathReason(dto.getDeathReason());
        existing.setReceivingUnit(dto.getReceivingUnit());
        existing.setRemark(dto.getRemark());

        validateDisposal(species, existing);

        existing = speciesDisposalRepository.save(existing);
        return DTOConverter.toDTO(existing);
    }

    @Transactional
    public void deleteDisposal(Long disposalId) {
        if (!speciesDisposalRepository.existsById(disposalId)) {
            throw new EntityNotFoundException("处置记录不存在，ID: " + disposalId);
        }
        speciesDisposalRepository.deleteById(disposalId);
    }

    private void validateDisposal(CaseSpecies species, SpeciesDisposal disposal) {
        if (disposal.getQuantity() <= 0) {
            throw new IllegalArgumentException("处置数量必须大于0");
        }

        int currentTotal = species.getDisposedQuantity();
        int newTotal = currentTotal + disposal.getQuantity();
        if (newTotal > species.getTotalQuantity()) {
            throw new IllegalArgumentException(
                String.format("处置数量超出查获总数！当前已处置%d只，本次登记%d只，查获总数%d只，超出%d只",
                    currentTotal, disposal.getQuantity(), species.getTotalQuantity(),
                    newTotal - species.getTotalQuantity())
            );
        }

        if (disposal.getDisposalType() == DisposalType.DEAD &&
            (disposal.getDeathReason() == null || disposal.getDeathReason().isBlank())) {
            throw new IllegalArgumentException("死亡处置必须填写死亡原因");
        }

        if (disposal.getDisposalType() == DisposalType.RELEASED) {
            if (disposal.getDisposalLocation() == null || disposal.getDisposalLocation().isBlank()) {
                throw new IllegalArgumentException("放生必须填写放生地点");
            }
            if (disposal.getReleaseDate() == null) {
                throw new IllegalArgumentException("放生必须填写放生日期");
            }
        }

        if (disposal.getDisposalType() == DisposalType.TRANSFERRED_FOR_IDENTIFICATION) {
            if (disposal.getReceivingUnit() == null || disposal.getReceivingUnit().isBlank()) {
                throw new IllegalArgumentException("移交鉴定必须填写接收单位");
            }
        }
    }

    public Map<String, Object> getBalanceCheckResult(Long speciesId) {
        CaseSpecies species = caseSpeciesRepository.findByIdWithDisposals(speciesId);
        if (species == null) {
            throw new EntityNotFoundException("物种记录不存在，ID: " + speciesId);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("speciesId", species.getId());
        result.put("speciesName", species.getSpeciesName());
        result.put("totalQuantity", species.getTotalQuantity());
        result.put("disposedQuantity", species.getDisposedQuantity());
        result.put("unaccountedQuantity", species.getUnaccountedQuantity());
        result.put("isBalanced", species.isQuantityBalanced());
        result.put("balanceStatus", species.getBalanceStatus());
        result.put("hasAbnormality", species.hasAbnormality());
        result.put("abnormalityDescription", species.getAbnormalityDescription());

        Map<DisposalType, Integer> typeBreakdown = new HashMap<>();
        for (DisposalType type : DisposalType.values()) {
            typeBreakdown.put(type, species.getQuantityByType(type));
        }
        result.put("disposalTypeBreakdown", typeBreakdown);

        result.put("aliveQuantity", species.getAliveQuantity());
        result.put("deadQuantity", species.getDeadQuantity());

        return result;
    }

    public List<Map<String, Object>> getUnbalancedSpecies() {
        List<Object[]> raw = speciesDisposalRepository.findUnbalancedSpecies();
        return raw.stream().map(row -> {
            Map<String, Object> item = new HashMap<>();
            item.put("speciesId", row[0]);
            item.put("speciesName", row[1]);
            item.put("totalQuantity", row[2]);
            item.put("disposedQuantity", row[3]);
            item.put("unaccountedQuantity", ((Number) row[2]).intValue() - ((Number) row[3]).intValue());
            return item;
        }).collect(Collectors.toList());
    }
}
