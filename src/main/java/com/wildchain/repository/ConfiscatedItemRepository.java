package com.wildchain.repository;

import com.wildchain.entity.ConfiscatedItem;
import com.wildchain.enums.ConfiscatedDisposalMethod;
import com.wildchain.enums.ConfiscatedDisposalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConfiscatedItemRepository extends JpaRepository<ConfiscatedItem, Long> {

    List<ConfiscatedItem> findByCaseInfoIdOrderBySeizureDateAsc(Long caseId);

    List<ConfiscatedItem> findByDisposalStatus(ConfiscatedDisposalStatus status);

    List<ConfiscatedItem> findByDisposalMethod(ConfiscatedDisposalMethod method);

    @Query("SELECT ci.disposalMethod, COUNT(ci), COALESCE(SUM(ci.estimatedValue), 0) " +
           "FROM ConfiscatedItem ci WHERE ci.disposalMethod IS NOT NULL " +
           "GROUP BY ci.disposalMethod")
    List<Object[]> countByDisposalMethod();

    @Query("SELECT ci.disposalStatus, COUNT(ci), COALESCE(SUM(ci.estimatedValue), 0) " +
           "FROM ConfiscatedItem ci GROUP BY ci.disposalStatus")
    List<Object[]> countByDisposalStatus();

    @Query("SELECT ci.category, COUNT(ci), COALESCE(SUM(ci.estimatedValue), 0) " +
           "FROM ConfiscatedItem ci GROUP BY ci.category")
    List<Object[]> countByCategory();
}
