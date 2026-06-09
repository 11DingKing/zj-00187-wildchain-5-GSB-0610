package com.wildchain.controller;

import com.wildchain.dto.PersonDTO;
import com.wildchain.service.PersonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cases/{caseId}/persons")
@Tag(name = "涉案人员管理", description = "案件涉案人员的增删改查接口")
public class PersonController {

    @Autowired
    private PersonService personService;

    @GetMapping
    @Operation(summary = "获取案件的所有涉案人员")
    public ResponseEntity<List<PersonDTO>> getPersonsByCaseId(
            @Parameter(description = "案件ID") @PathVariable Long caseId) {
        return ResponseEntity.ok(personService.findByCaseId(caseId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取人员详情")
    public ResponseEntity<PersonDTO> getPersonById(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "人员ID") @PathVariable Long id) {
        return ResponseEntity.ok(personService.findById(id));
    }

    @GetMapping("/search")
    @Operation(summary = "按姓名搜索人员")
    public ResponseEntity<List<PersonDTO>> searchPersonsByName(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "姓名关键词") @RequestParam String name) {
        return ResponseEntity.ok(personService.findByNameContaining(name));
    }

    @PostMapping
    @Operation(summary = "添加涉案人员")
    public ResponseEntity<PersonDTO> addPerson(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Valid @RequestBody PersonDTO dto) {
        return ResponseEntity.ok(personService.create(caseId, dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新人员信息")
    public ResponseEntity<PersonDTO> updatePerson(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "人员ID") @PathVariable Long id,
            @Valid @RequestBody PersonDTO dto) {
        return ResponseEntity.ok(personService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除人员")
    public ResponseEntity<Void> deletePerson(
            @Parameter(description = "案件ID") @PathVariable Long caseId,
            @Parameter(description = "人员ID") @PathVariable Long id) {
        personService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
