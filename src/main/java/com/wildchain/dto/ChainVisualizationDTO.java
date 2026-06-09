package com.wildchain.dto;

import lombok.Data;
import java.util.List;

@Data
public class ChainVisualizationDTO {

    private Long caseId;
    private String caseNumber;
    private String caseName;
    private List<Node> nodes;
    private List<Link> links;
    private List<BreakpointInfo> breakpoints;

    @Data
    public static class Node {
        private Long id;
        private String name;
        private String role;
        private String roleDescription;
        private String actionTime;
        private String actionLocation;
        private Integer x;
        private Integer y;
        private Boolean isBreakpoint;
    }

    @Data
    public static class Link {
        private Long source;
        private Long target;
        private String description;
        private Boolean isBroken;
        private String brokenReason;
    }

    @Data
    public static class BreakpointInfo {
        private Long sourceNodeId;
        private String sourceNodeName;
        private String sourceRole;
        private Long targetNodeId;
        private String targetNodeName;
        private String targetRole;
        private String missingRole;
        private String description;
    }
}
