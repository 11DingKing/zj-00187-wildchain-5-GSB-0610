package com.wildchain.entity;

import com.wildchain.enums.CompensationStatus;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "ecological_compensation")
public class EcologicalCompensation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    private CaseInfo caseInfo;

    @Column(nullable = false, length = 1000)
    private String damageDescription;

    @Column(nullable = false)
    private BigDecimal assessedDamageAmount;

    private String assessmentBasis;

    @Column(length = 2000)
    private String restorationPlan;

    @Column(length = 1000)
    private String restorationMethod;

    private LocalDate restorationDeadline;

    private BigDecimal requiredCompensationAmount;

    private BigDecimal paidCompensationAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CompensationStatus status;

    private LocalDate lastPaymentDate;

    @Column(length = 1000)
    private String supervisionUnit;

    @Column(length = 2000)
    private String restorationProgress;

    @Column(length = 1000)
    private String remark;

    public BigDecimal getRemainingAmount() {
        if (requiredCompensationAmount == null) return BigDecimal.ZERO;
        BigDecimal paid = paidCompensationAmount != null ? paidCompensationAmount : BigDecimal.ZERO;
        return requiredCompensationAmount.subtract(paid);
    }
}
