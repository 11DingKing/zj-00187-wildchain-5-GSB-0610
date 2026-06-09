package com.wildchain.repository;

import com.wildchain.entity.CaseInfo;
import com.wildchain.enums.CaseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CaseInfoRepository extends JpaRepository<CaseInfo, Long> {

    Optional<CaseInfo> findByCaseNumber(String caseNumber);

    List<CaseInfo> findByStatus(CaseStatus status);

    List<CaseInfo> findByHandlingUnit(String handlingUnit);

    @Query("SELECT c FROM CaseInfo c LEFT JOIN FETCH c.speciesList WHERE c.id = :id")
    Optional<CaseInfo> findByIdWithSpecies(Long id);

    @Query("SELECT c FROM CaseInfo c LEFT JOIN FETCH c.persons WHERE c.id = :id")
    Optional<CaseInfo> findByIdWithPersons(Long id);

    @Query("SELECT c FROM CaseInfo c LEFT JOIN FETCH c.chainNodes WHERE c.id = :id")
    Optional<CaseInfo> findByIdWithChainNodes(Long id);

    boolean existsByCaseNumber(String caseNumber);
}
