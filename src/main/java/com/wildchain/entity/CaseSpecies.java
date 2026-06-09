package com.wildchain.entity;

import com.wildchain.enums.DisposalType;
import com.wildchain.enums.ProtectionLevel;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
@Entity
@Table(name = "case_species")
public class CaseSpecies {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    private CaseInfo caseInfo;

    @Column(nullable = false)
    private String speciesName;

    private String scientificName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProtectionLevel protectionLevel;

    @Column(nullable = false)
    private Integer totalQuantity;

    @Column(nullable = false)
    private BigDecimal assessedValue;

    private String valueBasis;

    @OneToMany(mappedBy = "caseSpecies", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SpeciesDisposal> disposals = new ArrayList<>();

    @Column(length = 500)
    private String remark;

    public Integer getDisposedQuantity() {
        return disposals.stream()
                .mapToInt(SpeciesDisposal::getQuantity)
                .sum();
    }

    public Integer getAliveQuantity() {
        return disposals.stream()
                .filter(d -> d.getDisposalType().isAliveType())
                .mapToInt(SpeciesDisposal::getQuantity)
                .sum();
    }

    public Integer getDeadQuantity() {
        return disposals.stream()
                .filter(d -> d.getDisposalType().isDeadType())
                .mapToInt(SpeciesDisposal::getQuantity)
                .sum();
    }

    public Integer getSeizedQuantity() {
        return getQuantityByType(DisposalType.SEIZED);
    }

    public Integer getReleasedQuantity() {
        return getQuantityByType(DisposalType.RELEASED);
    }

    public Integer getConfiscatedQuantity() {
        return getQuantityByType(DisposalType.CONFISCATED);
    }

    public Integer getTransferredQuantity() {
        return getQuantityByType(DisposalType.TRANSFERRED_FOR_IDENTIFICATION);
    }

    public Integer getOtherQuantity() {
        return getQuantityByType(DisposalType.OTHER);
    }

    public Integer getQuantityByType(DisposalType type) {
        return disposals.stream()
                .filter(d -> d.getDisposalType() == type)
                .mapToInt(SpeciesDisposal::getQuantity)
                .sum();
    }

    public Map<DisposalType, Integer> getQuantityByTypeMap() {
        return disposals.stream()
                .collect(Collectors.groupingBy(
                        SpeciesDisposal::getDisposalType,
                        Collectors.summingInt(SpeciesDisposal::getQuantity)
                ));
    }

    public Integer getUnaccountedQuantity() {
        return totalQuantity - getDisposedQuantity();
    }

    public boolean isQuantityBalanced() {
        return getUnaccountedQuantity() == 0;
    }

    public String getBalanceStatus() {
        int diff = getUnaccountedQuantity();
        if (diff == 0) {
            return "已平账";
        } else if (diff > 0) {
            return "待处置 " + diff + " 只/条/头";
        } else {
            return "超登记 " + Math.abs(diff) + " 只/条/头";
        }
    }

    public boolean hasAbnormality() {
        return !isQuantityBalanced();
    }

    public String getAbnormalityDescription() {
        int diff = getUnaccountedQuantity();
        if (diff == 0) {
            return "";
        } else if (diff > 0) {
            return "查获总数 " + totalQuantity + "，已处置 " + getDisposedQuantity() + "，尚有 " + diff + " 只/条/头未完成处置登记";
        } else {
            return "查获总数 " + totalQuantity + "，已处置 " + getDisposedQuantity() + "，超登记 " + Math.abs(diff) + " 只/条/头，请核查处置记录";
        }
    }
}
