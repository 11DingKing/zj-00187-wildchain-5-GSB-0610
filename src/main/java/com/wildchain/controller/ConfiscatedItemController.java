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
@Tag(name = "赃款赃物罚没处置台账", description = "罚没物项的登记、处置流转及查询接口")
public class ConfiscatedItemController {

    @Autowired
    private ConfiscatedItemService confiscatedItemService;

    @GetMapping
    @Operation(summary = "获取案件下所有罚没物项")
    public ResponseEntity<List<ConfiscatedItemDTO>> getConfiscatedItems(
            @Parameter(description = "案件ID") @PathVariable Long caseId) {
        return ResponseEntity.ok(confiscatedItemService.findByCaseId(caseId));
    }

    @GetMapping("/{itemId}")
    @Operation(summary = "获取罚没物项详情")
    public ResponseEntity<ConfiscatedItemDTO> getConfiscatedItem(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物项ID") @PathVariable Long itemId) {
        return ResponseEntity.ok(confiscatedItemService.findById(itemId));
    }

    @PostMapping
    @Operation(summary = "新增罚没物项")
    public ResponseEntity<ConfiscatedItemDTO> createConfiscatedItem(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Valid @RequestBody ConfiscatedItemDTO dto) {
        return ResponseEntity.ok(confiscatedItemService.create(caseId, dto));
    }

    @PutMapping("/{itemId}")
    @Operation(summary = "更新罚没物项")
    public ResponseEntity<ConfiscatedItemDTO> updateConfiscatedItem(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物项ID") @PathVariable Long itemId,
            @Valid @RequestBody ConfiscatedItemDTO dto) {
        return ResponseEntity.ok(confiscatedItemService.update(itemId, dto));
    }

    @PatchMapping("/{itemId}/disposal")
    @Operation(summary = "更新罚没处置状态", description = "更新物项的处置方式、处置状态、处置时间和经办说明")
    public ResponseEntity<ConfiscatedItemDTO> updateDisposalStatus(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物项ID") @PathVariable Long itemId,
            @RequestBody Map<String, Object> request) {
        ConfiscationDisposalStatus status = ConfiscationDisposalStatus.valueOf((String) request.get("status"));
        ConfiscationDisposalMethod method = request.containsKey("method")
                ? ConfiscationDisposalMethod.valueOf((String) request.get("method")) : null;
        LocalDate disposalDate = request.containsKey("disposalDate")
                ? LocalDate.parse((String) request.get("disposalDate")) : null;
        String handlingNote = request.containsKey("handlingNote")
                ? (String) request.get("handlingNote") : null;
        return ResponseEntity.ok(confiscatedItemService.updateDisposalStatus(itemId, status, method, disposalDate, handlingNote));
    }

    @DeleteMapping("/{itemId}")
    @Operation(summary = "删除罚没物项")
    public ResponseEntity<Void> deleteConfiscatedItem(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "物项ID") @PathVariable Long itemId) {
        confiscatedItemService.delete(itemId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "按处置状态查询罚没物项")
    public ResponseEntity<List<ConfiscatedItemDTO>> getByStatus(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "处置状态") @PathVariable ConfiscationDisposalStatus status) {
        return ResponseEntity.ok(confiscatedItemService.findByStatus(status));
    }
}
