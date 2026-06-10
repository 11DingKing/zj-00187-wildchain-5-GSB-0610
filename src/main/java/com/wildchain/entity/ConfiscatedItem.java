package com.wildchain.entity;

import com.wildchain.enums.ConfiscatedItemCategory;
import com.wildchain.enums.ConfiscationDisposalMethod;
import com.wildchain.enums.ConfiscationDisposalStatus;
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

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal estimatedValue;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, length = 50)
    private String unit;

    @Column(nullable = false)
    private LocalDate seizureDate;

    @Enumerated(EnumType.STRING)
    private ConfiscationDisposalMethod disposalMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConfiscationDisposalStatus disposalStatus;

    private LocalDate disposalDate;

    @Column(length = 1000)
    private String handlingNotes;

    @Column(length = 500)
    private String remark;

    @Column(nullable = false)
    private LocalDate createdAt;

    @Column(nullable = false)
    private LocalDate updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
        updatedAt = LocalDate.now();
        if (disposalStatus == null) {
            disposalStatus = ConfiscationDisposalStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDate.now();
    }
}
