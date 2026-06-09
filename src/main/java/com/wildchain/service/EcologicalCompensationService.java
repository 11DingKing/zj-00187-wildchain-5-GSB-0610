package com.wildchain.service;

import com.wildchain.dto.EcologicalCompensationDTO;
import com.wildchain.entity.CaseInfo;
import com.wildchain.entity.EcologicalCompensation;
import com.wildchain.enums.CompensationStatus;
import com.wildchain.repository.CaseInfoRepository;
import com.wildchain.repository.EcologicalCompensationRepository;
import com.wildchain.util.DTOConverter;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EcologicalCompensationService {

    @Autowired
    private EcologicalCompensationRepository compensationRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    public EcologicalCompensationDTO findByCaseId(Long caseId) {
        EcologicalCompensation compensation = compensationRepository.findByCaseInfoId(caseId)
                .orElseThrow(() -> new EntityNotFoundException("生态赔偿记录不存在，案件ID: " + caseId));
        return DTOConverter.toDTO(compensation);
    }

    public List<EcologicalCompensationDTO> findByStatus(CompensationStatus status) {
        return compensationRepository.findByStatus(status).stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public EcologicalCompensationDTO create(Long caseId, EcologicalCompensationDTO dto) {
        CaseInfo caseInfo = caseInfoRepository.findById(caseId)
                .orElseThrow(() -> new EntityNotFoundException("案件不存在，ID: " + caseId));

        if (compensationRepository.findByCaseInfoId(caseId).isPresent()) {
            throw new IllegalArgumentException("该案件已存在生态赔偿记录");
        }

        EcologicalCompensation compensation = DTOConverter.toEntity(dto);
        compensation.setCaseInfo(caseInfo);
        caseInfo.setEcologicalCompensation(compensation);
        compensation = compensationRepository.save(compensation);
        return DTOConverter.toDTO(compensation);
    }

    @Transactional
    public EcologicalCompensationDTO update(Long caseId, EcologicalCompensationDTO dto) {
        EcologicalCompensation existing = compensationRepository.findByCaseInfoId(caseId)
                .orElseThrow(() -> new EntityNotFoundException("生态赔偿记录不存在，案件ID: " + caseId));

        existing.setDamageDescription(dto.getDamageDescription());
        existing.setAssessedDamageAmount(dto.getAssessedDamageAmount());
        existing.setAssessmentBasis(dto.getAssessmentBasis());
        existing.setRestorationPlan(dto.getRestorationPlan());
        existing.setRestorationMethod(dto.getRestorationMethod());
        existing.setRestorationDeadline(dto.getRestorationDeadline());
        existing.setRequiredCompensationAmount(dto.getRequiredCompensationAmount());
        existing.setPaidCompensationAmount(dto.getPaidCompensationAmount());
        existing.setStatus(dto.getStatus());
        existing.setLastPaymentDate(dto.getLastPaymentDate());
        existing.setSupervisionUnit(dto.getSupervisionUnit());
        existing.setRestorationProgress(dto.getRestorationProgress());
        existing.setRemark(dto.getRemark());

        existing = compensationRepository.save(existing);
        return DTOConverter.toDTO(existing);
    }

    @Transactional
    public EcologicalCompensationDTO recordPayment(Long caseId, BigDecimal amount) {
        EcologicalCompensation existing = compensationRepository.findByCaseInfoId(caseId)
                .orElseThrow(() -> new EntityNotFoundException("生态赔偿记录不存在，案件ID: " + caseId));

        BigDecimal currentPaid = existing.getPaidCompensationAmount() != null 
                ? existing.getPaidCompensationAmount() : BigDecimal.ZERO;
        BigDecimal newPaid = currentPaid.add(amount);
        existing.setPaidCompensationAmount(newPaid);
        existing.setLastPaymentDate(java.time.LocalDate.now());

        if (newPaid.compareTo(existing.getRequiredCompensationAmount()) >= 0) {
            existing.setStatus(CompensationStatus.FULLY_PAID);
        } else if (newPaid.compareTo(BigDecimal.ZERO) > 0) {
            existing.setStatus(CompensationStatus.PARTIAL);
        }

        existing = compensationRepository.save(existing);
        return DTOConverter.toDTO(existing);
    }

    @Transactional
    public void delete(Long caseId) {
        EcologicalCompensation compensation = compensationRepository.findByCaseInfoId(caseId)
                .orElseThrow(() -> new EntityNotFoundException("生态赔偿记录不存在，案件ID: " + caseId));
        CaseInfo caseInfo = compensation.getCaseInfo();
        if (caseInfo != null) {
            caseInfo.setEcologicalCompensation(null);
        }
        compensationRepository.delete(compensation);
    }
}
