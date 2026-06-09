package com.wildchain.repository;

import com.wildchain.entity.CaseSpecies;
import com.wildchain.enums.ProtectionLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CaseSpeciesRepository extends JpaRepository<CaseSpecies, Long> {

    List<CaseSpecies> findByCaseInfoId(Long caseId);

    List<CaseSpecies> findByProtectionLevel(ProtectionLevel protectionLevel);

    @Query("SELECT cs.speciesName, SUM(cs.totalQuantity) FROM CaseSpecies cs GROUP BY cs.speciesName")
    List<Object[]> countTotalBySpecies();

    @Query("SELECT cs.protectionLevel, SUM(cs.totalQuantity) FROM CaseSpecies cs GROUP BY cs.protectionLevel")
    List<Object[]> countTotalByProtectionLevel();

    @Query("SELECT cs FROM CaseSpecies cs LEFT JOIN FETCH cs.disposals WHERE cs.id = :id")
    CaseSpecies findByIdWithDisposals(Long id);
}
