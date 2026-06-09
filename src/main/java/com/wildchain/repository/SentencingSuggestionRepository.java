package com.wildchain.repository;

import com.wildchain.entity.SentencingSuggestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SentencingSuggestionRepository extends JpaRepository<SentencingSuggestion, Long> {

    Optional<SentencingSuggestion> findByChainNodeId(Long chainNodeId);
}
