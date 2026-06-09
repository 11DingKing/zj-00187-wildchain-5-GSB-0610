package com.wildchain.entity;

import com.wildchain.enums.NodeRole;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "chain_node")
public class ChainNode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    private CaseInfo caseInfo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "person_id", nullable = false)
    private Person person;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NodeRole role;

    @Column(nullable = false)
    private LocalDateTime actionTime;

    @Column(nullable = false)
    private String actionLocation;

    @Column(nullable = false, length = 1000)
    private String actionDescription;

    private String onlinePlatform;

    private String onlineStoreName;

    @Column(length = 2000)
    private String transactionDetails;

    @OneToOne(mappedBy = "chainNode", cascade = CascadeType.ALL)
    private SentencingSuggestion sentencingSuggestion;

    @ManyToMany
    @JoinTable(
        name = "node_relation",
        joinColumns = @JoinColumn(name = "current_node_id"),
        inverseJoinColumns = @JoinColumn(name = "upstream_node_id")
    )
    private List<ChainNode> upstreamNodes = new ArrayList<>();

    @ManyToMany(mappedBy = "upstreamNodes")
    private List<ChainNode> downstreamNodes = new ArrayList<>();

    @Column(length = 1000)
    private String remark;
}
