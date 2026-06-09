package com.wildchain.controller;

import com.wildchain.dto.CaseInfoDTO;
import com.wildchain.enums.CaseStatus;
import com.wildchain.service.CaseInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cases")
@Tag(name = "案件管理", description = "案件信息的增删改查接口")
public class CaseInfoController {

    @Autowired
    private CaseInfoService caseInfoService;

    @GetMapping
    @Operation(summary = "获取所有案件列表")
    public ResponseEntity<List<CaseInfoDTO>> getAllCases() {
        return ResponseEntity.ok(caseInfoService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取案件信息")
    public ResponseEntity<CaseInfoDTO> getCaseById(
            @Parameter(description = "案件ID") @PathVariable Long id) {
        return ResponseEntity.ok(caseInfoService.findById(id));
    }

    @GetMapping("/number/{caseNumber}")
    @Operation(summary = "根据案件编号获取案件信息")
    public ResponseEntity<CaseInfoDTO> getCaseByNumber(
            @Parameter(description = "案件编号") @PathVariable String caseNumber) {
        return ResponseEntity.ok(caseInfoService.findByCaseNumber(caseNumber));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "根据状态获取案件列表")
    public ResponseEntity<List<CaseInfoDTO>> getCasesByStatus(
            @Parameter(description = "案件状态") @PathVariable CaseStatus status) {
        return ResponseEntity.ok(caseInfoService.findByStatus(status));
    }

    @GetMapping("/{id}/detail")
    @Operation(summary = "获取案件完整详情（含物种、人员、链条、赔偿）")
    public ResponseEntity<CaseInfoDTO> getCaseDetail(
            @Parameter(description = "案件ID") @PathVariable Long id) {
        return ResponseEntity.ok(caseInfoService.getCaseDetail(id));
    }

    @PostMapping
    @Operation(summary = "创建新案件")
    public ResponseEntity<CaseInfoDTO> createCase(@Valid @RequestBody CaseInfoDTO dto) {
        return ResponseEntity.ok(caseInfoService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新案件信息")
    public ResponseEntity<CaseInfoDTO> updateCase(
            @Parameter(description = "案件ID") @PathVariable Long id,
            @Valid @RequestBody CaseInfoDTO dto) {
        return ResponseEntity.ok(caseInfoService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除案件")
    public ResponseEntity<Void> deleteCase(
            @Parameter(description = "案件ID") @PathVariable Long id) {
        caseInfoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
