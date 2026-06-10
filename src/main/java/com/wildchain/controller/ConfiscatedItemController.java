package com.wildchain.controller;

import com.wildchain.dto.ConfiscatedItemDTO;
import com.wildchain.enums.ConfiscationDisposalMethod;
import com.wildchain.enums.ConfiscationDisposalStatus;
import com.wildchain.service.ConfiscatedItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cases/{caseId}/confiscated-items")
@Tag(name = "赃款赃物罚没处置台账", description = "赃款赃物罚没物品登记、处置流转及查询接口")
public class ConfiscatedItemController {

    @Autowired
    private ConfiscatedItemService confiscatedItemService;

    @GetMapping
    @Operation(summary = "获取案件下所有罚没物品")
    public ResponseEntity<List<ConfiscatedItemDTO>> getItemsByCase(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "处置状态筛选") @RequestParam(required = false) ConfiscationDisposalStatus status) {
        if (status != null) {
            return ResponseEntity.ok(confiscatedItemService.findByCaseIdAndStatus(caseId, status));
        }
        return ResponseEntity.ok(confiscatedItemService.findByCaseId(caseId));
    }

    @GetMapping("/{itemId}")
    @Operation(summary = "获取单个罚没物品详情")
    public ResponseEntity<ConfiscatedItemDTO> getItemById(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物品ID") @PathVariable Long itemId) {
        return ResponseEntity.ok(confiscatedItemService.findById(itemId));
    }

    @PostMapping
    @Operation(summary = "登记新罚没物品")
    public ResponseEntity<ConfiscatedItemDTO> createItem(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Valid @RequestBody ConfiscatedItemDTO dto) {
        return ResponseEntity.ok(confiscatedItemService.create(caseId, dto));
    }

    @PutMapping("/{itemId}")
    @Operation(summary = "更新罚没物品信息")
    public ResponseEntity<ConfiscatedItemDTO> updateItem(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物品ID") @PathVariable Long itemId,
            @Valid @RequestBody ConfiscatedItemDTO dto) {
        return ResponseEntity.ok(confiscatedItemService.update(itemId, dto));
    }

    @PostMapping("/{itemId}/dispose")
    @Operation(summary = "更新处置状态（流转操作）")
    public ResponseEntity<ConfiscatedItemDTO> updateDisposal(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物品ID") @PathVariable Long itemId,
            @RequestBody Map<String, Object> request) {
        ConfiscationDisposalStatus status = ConfiscationDisposalStatus.valueOf((String) request.get("status"));
        ConfiscationDisposalMethod method = null;
        if (request.get("disposalMethod") != null) {
            method = ConfiscationDisposalMethod.valueOf((String) request.get("disposalMethod"));
        }
        LocalDate disposalDate = null;
        if (request.get("disposalDate") != null) {
            disposalDate = LocalDate.parse((String) request.get("disposalDate"));
        }
        String handlingNotes = (String) request.get("handlingNotes");
        return ResponseEntity.ok(confiscatedItemService.updateDisposalStatus(itemId, status, method, disposalDate, handlingNotes));
    }

    @DeleteMapping("/{itemId}")
    @Operation(summary = "删除罚没物品记录")
    public ResponseEntity<Void> deleteItem(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物品ID") @PathVariable Long itemId) {
        confiscatedItemService.delete(itemId);
        return ResponseEntity.noContent().build();
    }
}
