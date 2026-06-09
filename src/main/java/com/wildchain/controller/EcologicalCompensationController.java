package com.wildchain.controller;

import com.wildchain.dto.EcologicalCompensationDTO;
import com.wildchain.enums.CompensationStatus;
import com.wildchain.service.EcologicalCompensationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cases/{caseId}/compensation")
@Tag(name = "生态赔偿管理", description = "生态损害赔偿的增删改查及赔偿跟踪接口")
public class EcologicalCompensationController {

    @Autowired
    private EcologicalCompensationService compensationService;

    @GetMapping
    @Operation(summary = "获取案件的生态赔偿信息")
    public ResponseEntity<EcologicalCompensationDTO> getCompensation(
            @Parameter(description = "案件ID") @PathVariable Long caseId) {
        return ResponseEntity.ok(compensationService.findByCaseId(caseId));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "按状态查询赔偿记录")
    public ResponseEntity<List<EcologicalCompensationDTO>> getCompensationsByStatus(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "赔偿状态") @PathVariable CompensationStatus status) {
        return ResponseEntity.ok(compensationService.findByStatus(status));
    }

    @PostMapping
    @Operation(summary = "创建生态赔偿记录")
    public ResponseEntity<EcologicalCompensationDTO> createCompensation(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Valid @RequestBody EcologicalCompensationDTO dto) {
        return ResponseEntity.ok(compensationService.create(caseId, dto));
    }

    @PutMapping
    @Operation(summary = "更新生态赔偿信息")
    public ResponseEntity<EcologicalCompensationDTO> updateCompensation(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Valid @RequestBody EcologicalCompensationDTO dto) {
        return ResponseEntity.ok(compensationService.update(caseId, dto));
    }

    @PostMapping("/payment")
    @Operation(summary = "记录赔偿付款")
    public ResponseEntity<EcologicalCompensationDTO> recordPayment(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @RequestBody Map<String, BigDecimal> request) {
        BigDecimal amount = request.get("amount");
        return ResponseEntity.ok(compensationService.recordPayment(caseId, amount));
    }

    @DeleteMapping
    @Operation(summary = "删除生态赔偿记录")
    public ResponseEntity<Void> deleteCompensation(
            @Parameter(description = "案件ID") @PathVariable Long caseId) {
        compensationService.delete(caseId);
        return ResponseEntity.noContent().build();
    }
}
