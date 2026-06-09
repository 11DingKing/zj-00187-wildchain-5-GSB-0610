package com.wildchain.controller;

import com.wildchain.dto.CaseSpeciesDTO;
import com.wildchain.enums.ProtectionLevel;
import com.wildchain.service.CaseSpeciesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cases/{caseId}/species")
@Tag(name = "涉案物种管理", description = "案件涉案物种的增删改查接口")
public class CaseSpeciesController {

    @Autowired
    private CaseSpeciesService caseSpeciesService;

    @GetMapping
    @Operation(summary = "获取案件的所有涉案物种")
    public ResponseEntity<List<CaseSpeciesDTO>> getSpeciesByCaseId(
            @Parameter(description = "案件ID") @PathVariable Long caseId) {
        return ResponseEntity.ok(caseSpeciesService.findByCaseId(caseId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取物种详情（含处置记录）")
    public ResponseEntity<CaseSpeciesDTO> getSpeciesById(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物种ID") @PathVariable Long id) {
        return ResponseEntity.ok(caseSpeciesService.findById(id));
    }

    @GetMapping("/level/{level}")
    @Operation(summary = "按保护级别查询物种")
    public ResponseEntity<List<CaseSpeciesDTO>> getSpeciesByProtectionLevel(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "保护级别") @PathVariable ProtectionLevel level) {
        return ResponseEntity.ok(caseSpeciesService.findByProtectionLevel(level));
    }

    @PostMapping
    @Operation(summary = "添加涉案物种")
    public ResponseEntity<CaseSpeciesDTO> addSpecies(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Valid @RequestBody CaseSpeciesDTO dto) {
        return ResponseEntity.ok(caseSpeciesService.create(caseId, dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新物种信息")
    public ResponseEntity<CaseSpeciesDTO> updateSpecies(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物种ID") @PathVariable Long id,
            @Valid @RequestBody CaseSpeciesDTO dto) {
        return ResponseEntity.ok(caseSpeciesService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除物种记录")
    public ResponseEntity<Void> deleteSpecies(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物种ID") @PathVariable Long id) {
        caseSpeciesService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
