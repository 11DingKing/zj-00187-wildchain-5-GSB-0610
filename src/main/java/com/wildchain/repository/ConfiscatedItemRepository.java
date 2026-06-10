package com.wildchain.repository;

import com.wildchain.entity.ConfiscatedItem;
import com.wildchain.enums.ConfiscatedItemCategory;
import com.wildchain.enums.ConfiscationDisposalMethod;
import com.wildchain.enums.ConfiscationDisposalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConfiscatedItemRepository extends JpaRepository<ConfiscatedItem, Long> {

    List<ConfiscatedItem> findByCaseInfoId(Long caseId);

    List<ConfiscatedItem> findByDisposalStatus(ConfiscationDisposalStatus status);

    List<ConfiscatedItem> findByDisposalMethod(ConfiscationDisposalMethod method);

    List<ConfiscatedItem> findByCategory(ConfiscatedItemCategory category);

    @Query("SELECT ci.disposalMethod, ci.disposalStatus, COUNT(ci), SUM(ci.estimatedValue) " +
           "FROM ConfiscatedItem ci GROUP BY ci.disposalMethod, ci.disposalStatus")
    List<Object[]> getDisposalMethodStatusStatistics();

    @Query("SELECT ci.category, COUNT(ci), SUM(ci.estimatedValue) " +
           "FROM ConfiscatedItem ci GROUP BY ci.category")
    List<Object[]> getCategoryStatistics();

    @Query("SELECT ci.disposalStatus, COUNT(ci), SUM(ci.estimatedValue) " +
           "FROM ConfiscatedItem ci GROUP BY ci.disposalStatus")
    List<Object[]> getStatusStatistics();

    @Query("SELECT ci.disposalMethod, COUNT(ci), SUM(ci.estimatedValue) " +
           "FROM ConfiscatedItem ci GROUP BY ci.disposalMethod")
    List<Object[]> getMethodStatistics();
}
