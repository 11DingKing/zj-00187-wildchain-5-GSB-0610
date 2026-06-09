package com.wildchain.repository;

import com.wildchain.entity.ChainNode;
import com.wildchain.enums.NodeRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChainNodeRepository extends JpaRepository<ChainNode, Long> {

    List<ChainNode> findByCaseInfoId(Long caseId);

    List<ChainNode> findByCaseInfoIdAndRole(Long caseId, NodeRole role);

    List<ChainNode> findByPersonId(Long personId);

    List<ChainNode> findByOnlinePlatformNotNull();

    @Query("SELECT cn.role, COUNT(cn) FROM ChainNode cn GROUP BY cn.role")
    List<Object[]> countByRole();

    @Query("SELECT cn.onlinePlatform, COUNT(cn) FROM ChainNode cn WHERE cn.onlinePlatform IS NOT NULL GROUP BY cn.onlinePlatform")
    List<Object[]> countByOnlinePlatform();

    @Query("SELECT cn FROM ChainNode cn LEFT JOIN FETCH cn.upstreamNodes WHERE cn.caseInfo.id = :caseId")
    List<ChainNode> findByCaseInfoIdWithUpstream(Long caseId);

    @Query("SELECT cn FROM ChainNode cn LEFT JOIN FETCH cn.downstreamNodes WHERE cn.caseInfo.id = :caseId")
    List<ChainNode> findByCaseInfoIdWithDownstream(Long caseId);

    @Query("SELECT cn FROM ChainNode cn LEFT JOIN FETCH cn.sentencingSuggestion WHERE cn.id = :id")
    ChainNode findByIdWithSentencing(Long id);
}
