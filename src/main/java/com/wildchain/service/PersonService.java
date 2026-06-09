package com.wildchain.service;

import com.wildchain.dto.PersonDTO;
import com.wildchain.entity.CaseInfo;
import com.wildchain.entity.Person;
import com.wildchain.repository.CaseInfoRepository;
import com.wildchain.repository.PersonRepository;
import com.wildchain.util.DTOConverter;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PersonService {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    public List<PersonDTO> findByCaseId(Long caseId) {
        return personRepository.findByCaseInfoId(caseId).stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    public PersonDTO findById(Long id) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("人员不存在，ID: " + id));
        return DTOConverter.toDTO(person);
    }

    public PersonDTO findByIdNumber(String idNumber) {
        Person person = personRepository.findByIdNumber(idNumber)
                .orElseThrow(() -> new EntityNotFoundException("人员不存在，身份证号: " + idNumber));
        return DTOConverter.toDTO(person);
    }

    public List<PersonDTO> findByNameContaining(String name) {
        return personRepository.findByNameContaining(name).stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public PersonDTO create(Long caseId, PersonDTO dto) {
        CaseInfo caseInfo = caseInfoRepository.findById(caseId)
                .orElseThrow(() -> new EntityNotFoundException("案件不存在，ID: " + caseId));

        if (personRepository.existsByIdNumber(dto.getIdNumber())) {
            throw new IllegalArgumentException("身份证号已存在: " + dto.getIdNumber());
        }

        Person person = DTOConverter.toEntity(dto);
        person.setCaseInfo(caseInfo);
        person = personRepository.save(person);
        return DTOConverter.toDTO(person);
    }

    @Transactional
    public PersonDTO update(Long id, PersonDTO dto) {
        Person existing = personRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("人员不存在，ID: " + id));

        if (!existing.getIdNumber().equals(dto.getIdNumber()) 
                && personRepository.existsByIdNumber(dto.getIdNumber())) {
            throw new IllegalArgumentException("身份证号已存在: " + dto.getIdNumber());
        }

        existing.setName(dto.getName());
        existing.setIdNumber(dto.getIdNumber());
        existing.setGender(dto.getGender());
        existing.setBirthDate(dto.getBirthDate());
        existing.setAddress(dto.getAddress());
        existing.setPhone(dto.getPhone());
        existing.setCriminalRecord(dto.getCriminalRecord());
        existing.setRemark(dto.getRemark());

        existing = personRepository.save(existing);
        return DTOConverter.toDTO(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!personRepository.existsById(id)) {
            throw new EntityNotFoundException("人员不存在，ID: " + id);
        }
        personRepository.deleteById(id);
    }
}
