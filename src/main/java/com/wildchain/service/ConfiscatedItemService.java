package com.wildchain.service;

import com.wildchain.dto.ConfiscatedItemDTO;
import com.wildchain.entity.CaseInfo;
import com.wildchain.entity.ConfiscatedItem;
import com.wildchain.enums.ConfiscationDisposalMethod;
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

    public List<ConfiscatedItemDTO> findByStatus(ConfiscationDisposalStatus status) {
        return confiscatedItemRepository.findByDisposalStatus(status).stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    public ConfiscatedItemDTO findById(Long id) {
        ConfiscatedItem item = confiscatedItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("罚没物项不存在，ID: " + id));
        return DTOConverter.toDTO(item);
    }

    @Transactional
    public ConfiscatedItemDTO create(Long caseId, ConfiscatedItemDTO dto) {
        CaseInfo caseInfo = caseInfoRepository.findById(caseId)
                .orElseThrow(() -> new EntityNotFoundException("案件不存在，ID: " + caseId));

        ConfiscatedItem item = DTOConverter.toEntity(dto);
        item.setCaseInfo(caseInfo);
        item = confiscatedItemRepository.save(item);
        return DTOConverter.toDTO(item);
    }

    @Transactional
    public ConfiscatedItemDTO update(Long itemId, ConfiscatedItemDTO dto) {
        ConfiscatedItem existing = confiscatedItemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("罚没物项不存在，ID: " + itemId));

        existing.setItemName(dto.getItemName());
        existing.setCategory(dto.getCategory());
        existing.setEstimatedValue(dto.getEstimatedValue());
        existing.setQuantity(dto.getQuantity());
        existing.setQuantityUnit(dto.getQuantityUnit());
        existing.setSeizureDate(dto.getSeizureDate());
        existing.setDisposalMethod(dto.getDisposalMethod());
        existing.setDisposalStatus(dto.getDisposalStatus());
        existing.setDisposalDate(dto.getDisposalDate());
        existing.setHandlingNote(dto.getHandlingNote());
        existing.setRemark(dto.getRemark());

        existing = confiscatedItemRepository.save(existing);
        return DTOConverter.toDTO(existing);
    }

    @Transactional
    public ConfiscatedItemDTO updateDisposalStatus(Long itemId, ConfiscationDisposalStatus status,
                                                    ConfiscationDisposalMethod method,
                                                    java.time.LocalDate disposalDate,
                                                    String handlingNote) {
        ConfiscatedItem existing = confiscatedItemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("罚没物项不存在，ID: " + itemId));

        existing.setDisposalStatus(status);
        if (method != null) {
            existing.setDisposalMethod(method);
        }
        if (disposalDate != null) {
            existing.setDisposalDate(disposalDate);
        }
        if (handlingNote != null) {
            existing.setHandlingNote(handlingNote);
        }

        existing = confiscatedItemRepository.save(existing);
        return DTOConverter.toDTO(existing);
    }

    @Transactional
    public void delete(Long itemId) {
        ConfiscatedItem item = confiscatedItemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("罚没物项不存在，ID: " + itemId));
        confiscatedItemRepository.delete(item);
    }
}
