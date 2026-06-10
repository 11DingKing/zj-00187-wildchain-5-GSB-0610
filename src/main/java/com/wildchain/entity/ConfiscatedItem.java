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

    @Column(nullable = false)
    private BigDecimal estimatedValue;

    @Column(nullable = false)
    private BigDecimal quantity;

    @Column(nullable = false)
    private String unit;

    @Column(nullable = false)
    private LocalDate seizureDate;

    @Enumerated(EnumType.STRING)
    private ConfiscatedDisposalMethod disposalMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConfiscatedDisposalStatus disposalStatus;

    private LocalDate disposalDate;

    private String handler;

    private String receivingUnit;

    private String voucherNumber;

    @Column(length = 1000)
    private String disposalRemark;

    @Column(length = 1000)
    private String remark;
}
