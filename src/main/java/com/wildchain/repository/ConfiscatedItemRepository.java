package com.wildchain.repository;

import com.wildchain.entity.ConfiscatedItem;
import com.wildchain.enums.ConfiscatedDisposalMethod;
import com.wildchain.enums.ConfiscatedDisposalStatus;
import com.wildchain.enums.ConfiscatedItemCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ConfiscatedItemRepository extends JpaRepository<ConfiscatedItem, Long> {

    List<ConfiscatedItem> findByCaseInfoId(Long caseId);

    List<ConfiscatedItem> findByCaseInfoIdAndDisposalStatus(Long caseId, ConfiscatedDisposalStatus status);

    List<ConfiscatedItem> findByCategory(ConfiscatedItemCategory category);

    List<ConfiscatedItem> findByDisposalStatus(ConfiscatedDisposalStatus status);

    List<ConfiscatedItem> findByDisposalMethod(ConfiscatedDisposalMethod method);

    @Query("SELECT ci.category, COUNT(ci), COALESCE(SUM(ci.assessedValue), 0) " +
           "FROM ConfiscatedItem ci GROUP BY ci.category")
    List<Object[]> countByCategory();

    @Query("SELECT ci.disposalStatus, COUNT(ci), COALESCE(SUM(ci.assessedValue), 0) " +
           "FROM ConfiscatedItem ci GROUP BY ci.disposalStatus")
    List<Object[]> countByDisposalStatus();

    @Query("SELECT ci.disposalMethod, COUNT(ci), COALESCE(SUM(ci.assessedValue), 0) " +
           "FROM ConfiscatedItem ci WHERE ci.disposalMethod IS NOT NULL GROUP BY ci.disposalMethod")
    List<Object[]> countByDisposalMethod();

    @Query("SELECT ci.category, ci.disposalStatus, COUNT(ci), COALESCE(SUM(ci.assessedValue), 0) " +
           "FROM ConfiscatedItem ci GROUP BY ci.category, ci.disposalStatus")
    List<Object[]> countByCategoryAndStatus();

    @Query("SELECT ci.disposalMethod, ci.disposalStatus, COUNT(ci), COALESCE(SUM(ci.assessedValue), 0) " +
           "FROM ConfiscatedItem ci WHERE ci.disposalMethod IS NOT NULL GROUP BY ci.disposalMethod, ci.disposalStatus")
    List<Object[]> countByMethodAndStatus();

    @Query("SELECT COUNT(ci), COALESCE(SUM(ci.assessedValue), 0) FROM ConfiscatedItem ci")
    List<Object[]> getTotalStats();

    @Query("SELECT ci.caseInfo.id, COUNT(ci), COALESCE(SUM(ci.assessedValue), 0) " +
           "FROM ConfiscatedItem ci GROUP BY ci.caseInfo.id")
    List<Object[]> countByCase();
}
