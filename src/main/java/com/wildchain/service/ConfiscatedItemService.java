package com.wildchain.service;

import com.wildchain.dto.ConfiscatedItemDTO;
import com.wildchain.entity.CaseInfo;
import com.wildchain.entity.ConfiscatedItem;
import com.wildchain.enums.ConfiscatedDisposalMethod;
import com.wildchain.enums.ConfiscatedDisposalStatus;
import com.wildchain.repository.CaseInfoRepository;
import com.wildchain.repository.ConfiscatedItemRepository;
import com.wildchain.util.DTOConverter;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ConfiscatedItemService {

    @Autowired
    private ConfiscatedItemRepository confiscatedItemRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    public List<ConfiscatedItemDTO> findByCaseId(Long caseId) {
        if (!caseInfoRepository.existsById(caseId)) {
            throw new EntityNotFoundException("案件不存在，ID: " + caseId);
        }
        return confiscatedItemRepository.findByCaseInfoIdOrderBySeizureDateAsc(caseId).stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    public ConfiscatedItemDTO findById(Long id) {
        ConfiscatedItem item = confiscatedItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("罚没物项不存在，ID: " + id));
        return DTOConverter.toDTO(item);
    }

    public List<ConfiscatedItemDTO> findByStatus(ConfiscatedDisposalStatus status) {
        return confiscatedItemRepository.findByDisposalStatus(status).stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    public List<ConfiscatedItemDTO> findByMethod(ConfiscatedDisposalMethod method) {
        return confiscatedItemRepository.findByDisposalMethod(method).stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ConfiscatedItemDTO create(Long caseId, ConfiscatedItemDTO dto) {
        CaseInfo caseInfo = caseInfoRepository.findById(caseId)
                .orElseThrow(() -> new EntityNotFoundException("案件不存在，ID: " + caseId));

        ConfiscatedItem item = DTOConverter.toEntity(dto);
        item.setCaseInfo(caseInfo);
        if (item.getDisposalStatus() == null) {
            item.setDisposalStatus(ConfiscatedDisposalStatus.PENDING);
        }
        item = confiscatedItemRepository.save(item);
        return DTOConverter.toDTO(item);
    }

    @Transactional
    public ConfiscatedItemDTO update(Long id, ConfiscatedItemDTO dto) {
        ConfiscatedItem existing = confiscatedItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("罚没物项不存在，ID: " + id));

        existing.setItemName(dto.getItemName());
        existing.setCategory(dto.getCategory());
        existing.setEstimatedValue(dto.getEstimatedValue());
        existing.setQuantity(dto.getQuantity());
        existing.setUnit(dto.getUnit());
        existing.setSeizureDate(dto.getSeizureDate());
        existing.setDisposalMethod(dto.getDisposalMethod());
        existing.setDisposalStatus(dto.getDisposalStatus());
        existing.setDisposalDate(dto.getDisposalDate());
        existing.setHandler(dto.getHandler());
        existing.setReceivingUnit(dto.getReceivingUnit());
        existing.setVoucherNumber(dto.getVoucherNumber());
        existing.setDisposalRemark(dto.getDisposalRemark());
        existing.setRemark(dto.getRemark());

        existing = confiscatedItemRepository.save(existing);
        return DTOConverter.toDTO(existing);
    }

    @Transactional
    public ConfiscatedItemDTO updateDisposal(Long id,
                                             ConfiscatedDisposalMethod method,
                                             ConfiscatedDisposalStatus status,
                                             LocalDate disposalDate,
                                             String handler,
                                             String disposalRemark) {
        ConfiscatedItem existing = confiscatedItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("罚没物项不存在，ID: " + id));

        if (method != null) {
            existing.setDisposalMethod(method);
        }
        if (status != null) {
            existing.setDisposalStatus(status);
        }
        if (disposalDate != null) {
            existing.setDisposalDate(disposalDate);
        } else if (status == ConfiscatedDisposalStatus.COMPLETED && existing.getDisposalDate() == null) {
            existing.setDisposalDate(LocalDate.now());
        }
        if (handler != null && !handler.isBlank()) {
            existing.setHandler(handler);
        }
        if (disposalRemark != null && !disposalRemark.isBlank()) {
            existing.setDisposalRemark(disposalRemark);
        }

        existing = confiscatedItemRepository.save(existing);
        return DTOConverter.toDTO(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!confiscatedItemRepository.existsById(id)) {
            throw new EntityNotFoundException("罚没物项不存在，ID: " + id);
        }
        confiscatedItemRepository.deleteById(id);
    }
}
