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

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "赃款赃物罚没处置台账", description = "案件涉案罚没物项的登记与处置流转接口")
public class ConfiscatedItemController {

    @Autowired
    private ConfiscatedItemService confiscatedItemService;

    @GetMapping("/cases/{caseId}/confiscated-items")
    @Operation(summary = "查询案件下所有罚没物项及处置进度")
    public ResponseEntity<List<ConfiscatedItemDTO>> listByCase(
            @Parameter(description = "案件ID") @PathVariable Long caseId) {
        return ResponseEntity.ok(confiscatedItemService.findByCaseId(caseId));
    }

    @PostMapping("/cases/{caseId}/confiscated-items")
    @Operation(summary = "为案件登记罚没物项")
    public ResponseEntity<ConfiscatedItemDTO> create(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Valid @RequestBody ConfiscatedItemDTO dto) {
        return ResponseEntity.ok(confiscatedItemService.create(caseId, dto));
    }

    @GetMapping("/confiscated-items/{id}")
    @Operation(summary = "获取罚没物项详情")
    public ResponseEntity<ConfiscatedItemDTO> getById(
            @Parameter(description = "罚没物项ID") @PathVariable Long id) {
        return ResponseEntity.ok(confiscatedItemService.findById(id));
    }

    @PutMapping("/confiscated-items/{id}")
    @Operation(summary = "更新罚没物项")
    public ResponseEntity<ConfiscatedItemDTO> update(
            @Parameter(description = "罚没物项ID") @PathVariable Long id,
            @Valid @RequestBody ConfiscatedItemDTO dto) {
        return ResponseEntity.ok(confiscatedItemService.update(id, dto));
    }

    @PostMapping("/confiscated-items/{id}/disposal")
    @Operation(summary = "更新罚没物项处置流转（处置方式/状态）")
    public ResponseEntity<ConfiscatedItemDTO> updateDisposal(
            @Parameter(description = "罚没物项ID") @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        ConfiscatedDisposalMethod method = request.get("disposalMethod") != null
                ? ConfiscatedDisposalMethod.valueOf(request.get("disposalMethod").toString()) : null;
        ConfiscatedDisposalStatus status = request.get("disposalStatus") != null
                ? ConfiscatedDisposalStatus.valueOf(request.get("disposalStatus").toString()) : null;
        LocalDate disposalDate = request.get("disposalDate") != null
                ? LocalDate.parse(request.get("disposalDate").toString()) : null;
        String handler = request.get("handler") != null ? request.get("handler").toString() : null;
        String disposalRemark = request.get("disposalRemark") != null ? request.get("disposalRemark").toString() : null;
        return ResponseEntity.ok(confiscatedItemService.updateDisposal(
                id, method, status, disposalDate, handler, disposalRemark));
    }

    @DeleteMapping("/confiscated-items/{id}")
    @Operation(summary = "删除罚没物项")
    public ResponseEntity<Void> delete(
            @Parameter(description = "罚没物项ID") @PathVariable Long id) {
        confiscatedItemService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/confiscated-items/status/{status}")
    @Operation(summary = "按处置状态查询罚没物项")
    public ResponseEntity<List<ConfiscatedItemDTO>> listByStatus(
            @Parameter(description = "处置状态") @PathVariable ConfiscatedDisposalStatus status) {
        return ResponseEntity.ok(confiscatedItemService.findByStatus(status));
    }

    @GetMapping("/confiscated-items/method/{method}")
    @Operation(summary = "按处置方式查询罚没物项")
    public ResponseEntity<List<ConfiscatedItemDTO>> listByMethod(
            @Parameter(description = "处置方式") @PathVariable ConfiscatedDisposalMethod method) {
        return ResponseEntity.ok(confiscatedItemService.findByMethod(method));
    }
}
