package com.wildchain.controller;

import com.wildchain.dto.ConfiscatedItemDTO;
import com.wildchain.enums.ConfiscatedDisposalMethod;
import com.wildchain.enums.ConfiscatedDisposalStatus;
import com.wildchain.service.ConfiscatedItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cases/{caseId}/confiscated-items")
@Tag(name = "赃款赃物罚没处置管理", description = "涉案赃款赃物罚没处置台账的增删改查及处置流转接口")
public class ConfiscatedItemController {

    @Autowired
    private ConfiscatedItemService confiscatedItemService;

    @GetMapping
    @Operation(summary = "获取案件下所有罚没物品", description = "查询指定案件下的所有赃款赃物罚没物品及其处置进度")
    public ResponseEntity<List<ConfiscatedItemDTO>> getByCaseId(
            @Parameter(description = "案件ID") @PathVariable Long caseId) {
        return ResponseEntity.ok(confiscatedItemService.findByCaseId(caseId));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "按处置状态查询罚没物品", description = "查询指定案件下特定处置状态的罚没物品")
    public ResponseEntity<List<ConfiscatedItemDTO>> getByCaseIdAndStatus(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "处置状态") @PathVariable ConfiscatedDisposalStatus status) {
        return ResponseEntity.ok(confiscatedItemService.findByCaseIdAndStatus(caseId, status));
    }

    @GetMapping("/{itemId}")
    @Operation(summary = "获取单个罚没物品详情")
    public ResponseEntity<ConfiscatedItemDTO> getById(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "罚没物品ID") @PathVariable Long itemId) {
        return ResponseEntity.ok(confiscatedItemService.findById(itemId));
    }

    @PostMapping
    @Operation(summary = "新增罚没物品", description = "为案件登记新的赃款赃物罚没物品")
    public ResponseEntity<ConfiscatedItemDTO> create(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Valid @RequestBody ConfiscatedItemDTO dto) {
        return ResponseEntity.ok(confiscatedItemService.create(caseId, dto));
    }

    @PutMapping("/{itemId}")
    @Operation(summary = "更新罚没物品信息")
    public ResponseEntity<ConfiscatedItemDTO> update(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "罚没物品ID") @PathVariable Long itemId,
            @Valid @RequestBody ConfiscatedItemDTO dto) {
        return ResponseEntity.ok(confiscatedItemService.update(itemId, dto));
    }

    @PatchMapping("/{itemId}/status")
    @Operation(summary = "更新处置状态", description = "流转罚没物品的处置状态，可同时更新处置方式、经办人和说明")
    public ResponseEntity<ConfiscatedItemDTO> updateDisposalStatus(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "罚没物品ID") @PathVariable Long itemId,
            @Parameter(description = "新的处置状态") @RequestParam ConfiscatedDisposalStatus status,
            @Parameter(description = "处置方式") @RequestParam(required = false) ConfiscatedDisposalMethod method,
            @Parameter(description = "经办人") @RequestParam(required = false) String handler,
            @Parameter(description = "经办说明") @RequestParam(required = false) String remark) {
        return ResponseEntity.ok(confiscatedItemService.updateDisposalStatus(itemId, status, method, handler, remark));
    }

    @DeleteMapping("/{itemId}")
    @Operation(summary = "删除罚没物品")
    public ResponseEntity<Void> delete(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "罚没物品ID") @PathVariable Long itemId) {
        confiscatedItemService.delete(itemId);
        return ResponseEntity.noContent().build();
    }
}
