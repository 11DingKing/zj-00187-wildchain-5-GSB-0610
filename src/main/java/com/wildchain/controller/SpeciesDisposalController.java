package com.wildchain.controller;

import com.wildchain.dto.SpeciesDisposalDTO;
import com.wildchain.service.CaseSpeciesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cases/{caseId}/species/{speciesId}/disposals")
@Tag(name = "物种处置管理", description = "涉案物种处置记录的增删改查及平账核对接口")
public class SpeciesDisposalController {

    @Autowired
    private CaseSpeciesService caseSpeciesService;

    @PostMapping
    @Operation(summary = "新增处置记录", description = "登记物种处置记录，系统自动校验数量和必填字段")
    public ResponseEntity<SpeciesDisposalDTO> addDisposal(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物种ID") @PathVariable Long speciesId,
            @Valid @RequestBody SpeciesDisposalDTO dto) {
        dto.setSpeciesId(speciesId);
        return ResponseEntity.ok(caseSpeciesService.addDisposal(speciesId, dto));
    }

    @PutMapping("/{disposalId}")
    @Operation(summary = "更新处置记录", description = "更新物种处置记录，系统自动校验数量和必填字段")
    public ResponseEntity<SpeciesDisposalDTO> updateDisposal(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物种ID") @PathVariable Long speciesId,
            @Parameter(description = "处置记录ID") @PathVariable Long disposalId,
            @Valid @RequestBody SpeciesDisposalDTO dto) {
        dto.setSpeciesId(speciesId);
        dto.setId(disposalId);
        return ResponseEntity.ok(caseSpeciesService.updateDisposal(disposalId, dto));
    }

    @DeleteMapping("/{disposalId}")
    @Operation(summary = "删除处置记录")
    public ResponseEntity<Void> deleteDisposal(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物种ID") @PathVariable Long speciesId,
            @Parameter(description = "处置记录ID") @PathVariable Long disposalId) {
        caseSpeciesService.deleteDisposal(disposalId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/balance-check")
    @Operation(summary = "获取物种平账核对结果", description = "实时核对处置累计数与查获总数，返回平账状态和异常信息")
    public ResponseEntity<Map<String, Object>> getBalanceCheck(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物种ID") @PathVariable Long speciesId) {
        return ResponseEntity.ok(caseSpeciesService.getBalanceCheckResult(speciesId));
    }

    @GetMapping("/unbalanced")
    @Operation(summary = "获取所有未平账的物种", description = "查询所有处置数量与查获总数不一致的物种记录")
    public ResponseEntity<List<Map<String, Object>>> getUnbalancedSpecies(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物种ID") @PathVariable Long speciesId) {
        return ResponseEntity.ok(caseSpeciesService.getUnbalancedSpecies());
    }
}
