package com.wildchain.entity;

import com.wildchain.enums.CaseStatus;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "case_info")
public class CaseInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String caseNumber;

    @Column(nullable = false)
    private String caseName;

    @Column(length = 2000)
    private String caseDescription;

    @Column(nullable = false)
    private LocalDate filingDate;

    private LocalDate closingDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CaseStatus status;

    private String handlingUnit;

    private String caseHandler;

    @OneToMany(mappedBy = "caseInfo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CaseSpecies> speciesList = new ArrayList<>();

    @OneToMany(mappedBy = "caseInfo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Person> persons = new ArrayList<>();

    @OneToMany(mappedBy = "caseInfo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChainNode> chainNodes = new ArrayList<>();

    @OneToOne(mappedBy = "caseInfo", cascade = CascadeType.ALL)
    private EcologicalCompensation ecologicalCompensation;

    @OneToMany(mappedBy = "caseInfo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ConfiscatedItem> confiscatedItems = new ArrayList<>();

    @Column(nullable = false)
    private LocalDate createdAt;

    @Column(nullable = false)
    private LocalDate updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
        updatedAt = LocalDate.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDate.now();
    }
}
