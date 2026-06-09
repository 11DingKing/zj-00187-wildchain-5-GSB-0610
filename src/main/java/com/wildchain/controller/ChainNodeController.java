package com.wildchain.controller;

import com.wildchain.dto.ChainNodeDTO;
import com.wildchain.dto.ChainVisualizationDTO;
import com.wildchain.dto.SentencingSuggestionDTO;
import com.wildchain.enums.NodeRole;
import com.wildchain.service.ChainNodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cases/{caseId}/nodes")
@Tag(name = "犯罪链条管理", description = "犯罪链条节点的增删改查及可视化接口")
public class ChainNodeController {

    @Autowired
    private ChainNodeService chainNodeService;

    @GetMapping
    @Operation(summary = "获取案件的所有链条节点（含上下游关系）")
    public ResponseEntity<List<ChainNodeDTO>> getNodesByCaseId(
            @Parameter(description = "案件ID") @PathVariable Long caseId) {
        return ResponseEntity.ok(chainNodeService.findByCaseId(caseId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取节点详情（含量刑建议）")
    public ResponseEntity<ChainNodeDTO> getNodeById(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "节点ID") @PathVariable Long id) {
        return ResponseEntity.ok(chainNodeService.findById(id));
    }

    @GetMapping("/role/{role}")
    @Operation(summary = "按角色获取节点列表")
    public ResponseEntity<List<ChainNodeDTO>> getNodesByRole(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "角色类型") @PathVariable NodeRole role) {
        return ResponseEntity.ok(chainNodeService.findByCaseIdAndRole(caseId, role));
    }

    @GetMapping("/visualization")
    @Operation(summary = "获取链条可视化数据")
    public ResponseEntity<ChainVisualizationDTO> getChainVisualization(
            @Parameter(description = "案件ID") @PathVariable Long caseId) {
        return ResponseEntity.ok(chainNodeService.getChainVisualization(caseId));
    }

    @PostMapping
    @Operation(summary = "添加链条节点")
    public ResponseEntity<ChainNodeDTO> addNode(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Valid @RequestBody ChainNodeDTO dto) {
        return ResponseEntity.ok(chainNodeService.create(caseId, dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新节点信息")
    public ResponseEntity<ChainNodeDTO> updateNode(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "节点ID") @PathVariable Long id,
            @Valid @RequestBody ChainNodeDTO dto) {
        return ResponseEntity.ok(chainNodeService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除节点")
    public ResponseEntity<Void> deleteNode(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "节点ID") @PathVariable Long id) {
        chainNodeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/sentencing")
    @Operation(summary = "设置节点量刑建议")
    public ResponseEntity<SentencingSuggestionDTO> setSentencingSuggestion(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "节点ID") @PathVariable Long id,
            @Valid @RequestBody SentencingSuggestionDTO dto) {
        return ResponseEntity.ok(chainNodeService.setSentencingSuggestion(id, dto));
    }
}
