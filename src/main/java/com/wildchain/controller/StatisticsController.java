package com.wildchain.controller;

import com.wildchain.dto.StatisticsDTO;
import com.wildchain.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistics")
@Tag(name = "统计分析", description = "各类统计数据查询接口")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping
    @Operation(summary = "获取全部统计数据")
    public ResponseEntity<StatisticsDTO> getOverallStatistics() {
        return ResponseEntity.ok(statisticsService.getOverallStatistics());
    }

    @GetMapping("/species")
    @Operation(summary = "获取物种统计数据")
    public ResponseEntity<StatisticsDTO.SpeciesStatistics> getSpeciesStatistics() {
        return ResponseEntity.ok(statisticsService.getSpeciesStatistics());
    }

    @GetMapping("/chain-nodes")
    @Operation(summary = "获取链条节点统计数据")
    public ResponseEntity<StatisticsDTO.ChainNodeStatistics> getChainNodeStatistics() {
        return ResponseEntity.ok(statisticsService.getChainNodeStatistics());
    }

    @GetMapping("/online-platforms")
    @Operation(summary = "获取网络销售平台统计数据")
    public ResponseEntity<StatisticsDTO.OnlinePlatformStatistics> getOnlinePlatformStatistics() {
        return ResponseEntity.ok(statisticsService.getOnlinePlatformStatistics());
    }

    @GetMapping("/compensation")
    @Operation(summary = "获取生态赔偿统计数据")
    public ResponseEntity<StatisticsDTO.CompensationStatistics> getCompensationStatistics() {
        return ResponseEntity.ok(statisticsService.getCompensationStatistics());
    }

    @GetMapping("/confiscated-items")
    @Operation(summary = "获取赃款赃物罚没处置统计数据")
    public ResponseEntity<StatisticsDTO.ConfiscatedItemStatistics> getConfiscatedItemStatistics() {
        return ResponseEntity.ok(statisticsService.getConfiscatedItemStatistics());
    }
}
