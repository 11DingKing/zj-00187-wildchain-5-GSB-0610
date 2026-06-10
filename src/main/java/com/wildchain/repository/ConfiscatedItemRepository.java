package com.wildchain.repository;

import com.wildchain.entity.ConfiscatedItem;
import com.wildchain.enums.ConfiscationDisposalMethod;
import com.wildchain.enums.ConfiscationDisposalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConfiscatedItemRepository extends JpaRepository<ConfiscatedItem, Long> {

    List<ConfiscatedItem> findByCaseInfoId(Long caseId);

    List<ConfiscatedItem> findByCaseInfoIdAndDisposalStatus(Long caseId, ConfiscationDisposalStatus status);

    @Query("SELECT ci.disposalMethod, ci.disposalStatus, COUNT(ci), SUM(ci.estimatedValue), SUM(ci.quantity) FROM ConfiscatedItem ci GROUP BY ci.disposalMethod, ci.disposalStatus")
    List<Object[]> getConfiscationStatistics();

    @Query("SELECT SUM(ci.estimatedValue) FROM ConfiscatedItem ci")
    java.math.BigDecimal getTotalEstimatedValue();

    @Query("SELECT COUNT(ci) FROM ConfiscatedItem ci")
    Long getTotalItemCount();
}
