package com.wildchain.entity;

import com.wildchain.enums.DisposalType;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "species_disposal")
public class SpeciesDisposal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "species_id", nullable = false)
    private CaseSpecies caseSpecies;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DisposalType disposalType;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private LocalDate disposalDate;

    private String disposalLocation;

    private LocalDate releaseDate;

    private String handler;

    private String voucherNumber;

    private String deathReason;

    private String receivingUnit;

    @Column(length = 500)
    private String remark;
}
