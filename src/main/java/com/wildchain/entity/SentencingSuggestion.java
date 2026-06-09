package com.wildchain.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "sentencing_suggestion")
public class SentencingSuggestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "node_id", nullable = false)
    private ChainNode chainNode;

    @Column(nullable = false, length = 500)
    private String charges;

    @Column(length = 2000)
    private String legalBasis;

    @ElementCollection
    @CollectionTable(name = "sentencing_factor", joinColumns = @JoinColumn(name = "suggestion_id"))
    @Column(name = "factor")
    private List<String> aggravatingFactors = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "mitigating_factor", joinColumns = @JoinColumn(name = "suggestion_id"))
    @Column(name = "factor")
    private List<String> mitigatingFactors = new ArrayList<>();

    private BigDecimal suggestedFine;

    private Integer suggestedPrisonTermMonths;

    @Column(length = 2000)
    private String sentencingRecommendation;

    @Column(length = 1000)
    private String remark;
}
