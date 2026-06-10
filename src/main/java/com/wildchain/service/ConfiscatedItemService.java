package com.wildchain.service;

import com.wildchain.dto.ConfiscatedItemDTO;
import com.wildchain.entity.CaseInfo;
import com.wildchain.entity.ConfiscatedItem;
import com.wildchain.enums.ConfiscatedDisposalMethod;
import com.wildchain.enums.ConfiscatedDisposalStatus;
import com.wildchain.enums.ConfiscatedItemCategory;
import com.wildchain.repository.CaseInfoRepository;
import com.wildchain.repository.ConfiscatedItemRepository;
import com.wildchain.util.DTOConverter;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ConfiscatedItemService {

    @Autowired
    private ConfiscatedItemRepository confiscatedItemRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    public List<ConfiscatedItemDTO> findByCaseId(Long caseId) {
        return confiscatedItemRepository.findByCaseInfoId(caseId).stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    public List<ConfiscatedItemDTO> findByCaseIdAndStatus(Long caseId, ConfiscatedDisposalStatus status) {
        return confiscatedItemRepository.findByCaseInfoIdAndDisposalStatus(caseId, status).stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    public ConfiscatedItemDTO findById(Long id) {
        ConfiscatedItem item = confiscatedItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("罚没物品不存在，ID: " + id));
        return DTOConverter.toDTO(item);
    }

    public List<ConfiscatedItemDTO> findByCategory(ConfiscatedItemCategory category) {
        return confiscatedItemRepository.findByCategory(category).stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    public List<ConfiscatedItemDTO> findByDisposalStatus(ConfiscatedDisposalStatus status) {
        return confiscatedItemRepository.findByDisposalStatus(status).stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    public List<ConfiscatedItemDTO> findByDisposalMethod(ConfiscatedDisposalMethod method) {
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
                .orElseThrow(() -> new EntityNotFoundException("罚没物品不存在，ID: " + id));

        existing.setItemName(dto.getItemName());
        existing.setCategory(dto.getCategory());
        existing.setAssessedValue(dto.getAssessedValue());
        existing.setQuantity(dto.getQuantity());
        existing.setQuantityUnit(dto.getQuantityUnit());
        existing.setSeizureDate(dto.getSeizureDate());
        existing.setDisposalMethod(dto.getDisposalMethod());
        existing.setDisposalStatus(dto.getDisposalStatus());
        existing.setDisposalDate(dto.getDisposalDate());
        existing.setHandler(dto.getHandler());
        existing.setDisposalRemark(dto.getDisposalRemark());

        existing = confiscatedItemRepository.save(existing);
        return DTOConverter.toDTO(existing);
    }

    @Transactional
    public ConfiscatedItemDTO updateDisposalStatus(Long id, ConfiscatedDisposalStatus status,
                                                    ConfiscatedDisposalMethod method,
                                                    String handler, String remark) {
        ConfiscatedItem item = confiscatedItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("罚没物品不存在，ID: " + id));

        item.setDisposalStatus(status);
        if (method != null) {
            item.setDisposalMethod(method);
        }
        if (handler != null) {
            item.setHandler(handler);
        }
        if (remark != null) {
            item.setDisposalRemark(remark);
        }
        if (status == ConfiscatedDisposalStatus.COMPLETED && item.getDisposalDate() == null) {
            item.setDisposalDate(java.time.LocalDate.now());
        }

        item = confiscatedItemRepository.save(item);
        return DTOConverter.toDTO(item);
    }

    @Transactional
    public void delete(Long id) {
        if (!confiscatedItemRepository.existsById(id)) {
            throw new EntityNotFoundException("罚没物品不存在，ID: " + id);
        }
        confiscatedItemRepository.deleteById(id);
    }
}
