package com.wildchain.dto;

import com.wildchain.enums.NodeRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ChainNodeDTO {

    private Long id;

    private Long caseId;

    @NotNull(message = "人员ID不能为空")
    private Long personId;

    private String personName;

    @NotNull(message = "角色不能为空")
    private NodeRole role;

    private String roleDescription;

    @NotNull(message = "行为时间不能为空")
    private LocalDateTime actionTime;

    @NotBlank(message = "行为地点不能为空")
    private String actionLocation;

    @NotBlank(message = "行为描述不能为空")
    private String actionDescription;

    private String onlinePlatform;

    private String onlineStoreName;

    private String transactionDetails;

    private SentencingSuggestionDTO sentencingSuggestion;

    private List<Long> upstreamNodeIds;

    private List<String> upstreamNodeNames;

    private List<Long> downstreamNodeIds;

    private List<String> downstreamNodeNames;

    private String remark;
}
