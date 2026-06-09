package com.wildchain.repository;

import com.wildchain.entity.EcologicalCompensation;
import com.wildchain.enums.CompensationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EcologicalCompensationRepository extends JpaRepository<EcologicalCompensation, Long> {

    Optional<EcologicalCompensation> findByCaseInfoId(Long caseId);

    List<EcologicalCompensation> findByStatus(CompensationStatus status);

    @Query("SELECT ec.status, COUNT(ec), SUM(ec.requiredCompensationAmount), SUM(ec.paidCompensationAmount) FROM EcologicalCompensation ec GROUP BY ec.status")
    List<Object[]> getCompensationStatistics();
}
