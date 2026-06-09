package com.wildchain.service;

import com.wildchain.dto.CaseInfoDTO;
import com.wildchain.entity.CaseInfo;
import com.wildchain.enums.CaseStatus;
import com.wildchain.repository.CaseInfoRepository;
import com.wildchain.util.DTOConverter;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CaseInfoService {

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    public List<CaseInfoDTO> findAll() {
        return caseInfoRepository.findAll().stream()
                .map(this::initializeCompensation)
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    public CaseInfoDTO findById(Long id) {
        CaseInfo caseInfo = caseInfoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("案件不存在，ID: " + id));
        caseInfo = initializeCompensation(caseInfo);
        return DTOConverter.toDTO(caseInfo);
    }

    private CaseInfo initializeCompensation(CaseInfo caseInfo) {
        if (caseInfo.getEcologicalCompensation() != null) {
            caseInfo.getEcologicalCompensation().getId();
        }
        return caseInfo;
    }

    public CaseInfoDTO findByCaseNumber(String caseNumber) {
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber)
                .orElseThrow(() -> new EntityNotFoundException("案件不存在，编号: " + caseNumber));
        caseInfo = initializeCompensation(caseInfo);
        return DTOConverter.toDTO(caseInfo);
    }

    public List<CaseInfoDTO> findByStatus(CaseStatus status) {
        return caseInfoRepository.findByStatus(status).stream()
                .map(this::initializeCompensation)
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CaseInfoDTO create(CaseInfoDTO dto) {
        if (caseInfoRepository.existsByCaseNumber(dto.getCaseNumber())) {
            throw new IllegalArgumentException("案件编号已存在: " + dto.getCaseNumber());
        }
        CaseInfo caseInfo = DTOConverter.toEntity(dto);
        caseInfo = caseInfoRepository.save(caseInfo);
        return DTOConverter.toDTO(caseInfo);
    }

    @Transactional
    public CaseInfoDTO update(Long id, CaseInfoDTO dto) {
        CaseInfo existing = caseInfoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("案件不存在，ID: " + id));
        
        if (!existing.getCaseNumber().equals(dto.getCaseNumber()) 
                && caseInfoRepository.existsByCaseNumber(dto.getCaseNumber())) {
            throw new IllegalArgumentException("案件编号已存在: " + dto.getCaseNumber());
        }

        existing.setCaseNumber(dto.getCaseNumber());
        existing.setCaseName(dto.getCaseName());
        existing.setCaseDescription(dto.getCaseDescription());
        existing.setFilingDate(dto.getFilingDate());
        existing.setClosingDate(dto.getClosingDate());
        existing.setStatus(dto.getStatus());
        existing.setHandlingUnit(dto.getHandlingUnit());
        existing.setCaseHandler(dto.getCaseHandler());

        existing = caseInfoRepository.save(existing);
        return DTOConverter.toDTO(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!caseInfoRepository.existsById(id)) {
            throw new EntityNotFoundException("案件不存在，ID: " + id);
        }
        caseInfoRepository.deleteById(id);
    }

    public CaseInfoDTO getCaseDetail(Long id) {
        CaseInfo caseInfo = caseInfoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("案件不存在，ID: " + id));
        caseInfo.getSpeciesList().size();
        caseInfo.getPersons().size();
        caseInfo.getChainNodes().size();
        caseInfo = initializeCompensation(caseInfo);
        return DTOConverter.toDTO(caseInfo);
    }
}
