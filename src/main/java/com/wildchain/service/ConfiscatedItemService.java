package com.wildchain.service;

import com.wildchain.dto.ConfiscatedItemDTO;
import com.wildchain.entity.CaseInfo;
import com.wildchain.entity.ConfiscatedItem;
import com.wildchain.enums.ConfiscationDisposalStatus;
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

    public List<ConfiscatedItemDTO> findByCaseIdAndStatus(Long caseId, ConfiscationDisposalStatus status) {
        return confiscatedItemRepository.findByCaseInfoIdAndDisposalStatus(caseId, status).stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    public ConfiscatedItemDTO findById(Long id) {
        ConfiscatedItem item = confiscatedItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("罚没物品不存在，ID: " + id));
        return DTOConverter.toDTO(item);
    }

    @Transactional
    public ConfiscatedItemDTO create(Long caseId, ConfiscatedItemDTO dto) {
        CaseInfo caseInfo = caseInfoRepository.findById(caseId)
                .orElseThrow(() -> new EntityNotFoundException("案件不存在，ID: " + caseId));

        ConfiscatedItem item = DTOConverter.toEntity(dto);
        item.setCaseInfo(caseInfo);
        item = confiscatedItemRepository.save(item);
        caseInfo.getConfiscatedItems().add(item);
        return DTOConverter.toDTO(item);
    }

    @Transactional
    public ConfiscatedItemDTO update(Long id, ConfiscatedItemDTO dto) {
        ConfiscatedItem existing = confiscatedItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("罚没物品不存在，ID: " + id));

        existing.setItemName(dto.getItemName());
        existing.setCategory(dto.getCategory());
        existing.setEstimatedValue(dto.getEstimatedValue());
        existing.setQuantity(dto.getQuantity());
        existing.setUnit(dto.getUnit());
        existing.setSeizureDate(dto.getSeizureDate());
        existing.setDisposalMethod(dto.getDisposalMethod());
        existing.setDisposalStatus(dto.getDisposalStatus());
        existing.setDisposalDate(dto.getDisposalDate());
        existing.setHandlingNotes(dto.getHandlingNotes());
        existing.setRemark(dto.getRemark());

        existing = confiscatedItemRepository.save(existing);
        return DTOConverter.toDTO(existing);
    }

    @Transactional
    public ConfiscatedItemDTO updateDisposalStatus(Long id, ConfiscationDisposalStatus status,
                                                   com.wildchain.enums.ConfiscationDisposalMethod method,
                                                   java.time.LocalDate disposalDate, String handlingNotes) {
        ConfiscatedItem existing = confiscatedItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("罚没物品不存在，ID: " + id));

        existing.setDisposalStatus(status);
        if (method != null) {
            existing.setDisposalMethod(method);
        }
        if (disposalDate != null) {
            existing.setDisposalDate(disposalDate);
        }
        if (handlingNotes != null) {
            existing.setHandlingNotes(handlingNotes);
        }

        existing = confiscatedItemRepository.save(existing);
        return DTOConverter.toDTO(existing);
    }

    @Transactional
    public void delete(Long id) {
        ConfiscatedItem item = confiscatedItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("罚没物品不存在，ID: " + id));
        CaseInfo caseInfo = item.getCaseInfo();
        if (caseInfo != null) {
            caseInfo.getConfiscatedItems().remove(item);
        }
        confiscatedItemRepository.delete(item);
    }
}
