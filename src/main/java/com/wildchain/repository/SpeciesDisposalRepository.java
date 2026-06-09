package com.wildchain.repository;

import com.wildchain.entity.SpeciesDisposal;
import com.wildchain.enums.DisposalType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpeciesDisposalRepository extends JpaRepository<SpeciesDisposal, Long> {

    List<SpeciesDisposal> findByCaseSpeciesId(Long speciesId);

    List<SpeciesDisposal> findByDisposalType(DisposalType disposalType);

    @Query("SELECT sd.disposalType, SUM(sd.quantity) FROM SpeciesDisposal sd GROUP BY sd.disposalType")
    List<Object[]> countByDisposalType();

    @Query("SELECT sd.caseSpecies.speciesName, sd.disposalType, SUM(sd.quantity) " +
           "FROM SpeciesDisposal sd GROUP BY sd.caseSpecies.speciesName, sd.disposalType " +
           "ORDER BY sd.caseSpecies.speciesName, sd.disposalType")
    List<Object[]> countQuantityBySpeciesAndDisposalType();

    @Query("SELECT sd.caseSpecies.speciesName, " +
           "SUM(CASE WHEN sd.disposalType IN ('SEIZED', 'RELEASED', 'TRANSFERRED_FOR_IDENTIFICATION') THEN sd.quantity ELSE 0 END), " +
           "SUM(CASE WHEN sd.disposalType = 'DEAD' THEN sd.quantity ELSE 0 END) " +
           "FROM SpeciesDisposal sd GROUP BY sd.caseSpecies.speciesName")
    List<Object[]> countAliveDeadBySpecies();

    @Query("SELECT cs.id, cs.speciesName, cs.totalQuantity, " +
           "COALESCE(SUM(sd.quantity), 0) as disposedQuantity " +
           "FROM CaseSpecies cs LEFT JOIN cs.disposals sd " +
           "GROUP BY cs.id, cs.speciesName, cs.totalQuantity " +
           "HAVING cs.totalQuantity <> COALESCE(SUM(sd.quantity), 0)")
    List<Object[]> findUnbalancedSpecies();

    @Query("SELECT COUNT(DISTINCT cs.id) FROM CaseSpecies cs " +
           "LEFT JOIN cs.disposals sd " +
           "GROUP BY cs.id, cs.totalQuantity " +
           "HAVING cs.totalQuantity <> COALESCE(SUM(sd.quantity), 0)")
    Long countUnbalancedSpecies();
}
