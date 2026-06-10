package com.wildchain.entity;

import com.wildchain.enums.ConfiscatedDisposalMethod;
import com.wildchain.enums.ConfiscatedDisposalStatus;
import com.wildchain.enums.ConfiscatedItemCategory;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "confiscated_item")
public class ConfiscatedItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    private CaseInfo caseInfo;

    @Column(nullable = false)
    private String itemName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConfiscatedItemCategory category;

    private BigDecimal assessedValue;

    private Integer quantity;

    private String quantityUnit;

    @Column(nullable = false)
    private LocalDate seizureDate;

    @Enumerated(EnumType.STRING)
    private ConfiscatedDisposalMethod disposalMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConfiscatedDisposalStatus disposalStatus;

    private LocalDate disposalDate;

    private String handler;

    @Column(length = 1000)
    private String disposalRemark;

    @Column(nullable = false)
    private LocalDate createdAt;

    @Column(nullable = false)
    private LocalDate updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
        updatedAt = LocalDate.now();
        if (disposalStatus == null) {
            disposalStatus = ConfiscatedDisposalStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDate.now();
    }
}
