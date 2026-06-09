package com.wildchain.service;

import com.wildchain.dto.ChainNodeDTO;
import com.wildchain.dto.ChainVisualizationDTO;
import com.wildchain.dto.SentencingSuggestionDTO;
import com.wildchain.entity.*;
import com.wildchain.enums.NodeRole;
import com.wildchain.repository.*;
import com.wildchain.util.DTOConverter;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ChainNodeService {

    @Autowired
    private ChainNodeRepository chainNodeRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private SentencingSuggestionRepository sentencingSuggestionRepository;

    public List<ChainNodeDTO> findByCaseId(Long caseId) {
        List<ChainNode> nodes = chainNodeRepository.findByCaseInfoIdWithUpstream(caseId);
        List<ChainNode> nodesWithDownstream = chainNodeRepository.findByCaseInfoIdWithDownstream(caseId);
        
        Map<Long, ChainNode> nodeMap = nodes.stream()
                .collect(Collectors.toMap(ChainNode::getId, Function.identity()));
        
        for (ChainNode node : nodesWithDownstream) {
            ChainNode existing = nodeMap.get(node.getId());
            if (existing != null) {
                existing.setDownstreamNodes(node.getDownstreamNodes());
            }
        }
        
        return nodes.stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    public ChainNodeDTO findById(Long id) {
        ChainNode node = chainNodeRepository.findByIdWithSentencing(id);
        if (node == null) {
            throw new EntityNotFoundException("链条节点不存在，ID: " + id);
        }
        return DTOConverter.toDTO(node);
    }

    public List<ChainNodeDTO> findByCaseIdAndRole(Long caseId, NodeRole role) {
        return chainNodeRepository.findByCaseInfoIdAndRole(caseId, role).stream()
                .map(DTOConverter::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ChainNodeDTO create(Long caseId, ChainNodeDTO dto) {
        CaseInfo caseInfo = caseInfoRepository.findById(caseId)
                .orElseThrow(() -> new EntityNotFoundException("案件不存在，ID: " + caseId));

        Person person = personRepository.findById(dto.getPersonId())
                .orElseThrow(() -> new EntityNotFoundException("人员不存在，ID: " + dto.getPersonId()));

        ChainNode node = DTOConverter.toEntity(dto);
        node.setCaseInfo(caseInfo);
        node.setPerson(person);
        node.setOnlinePlatform(normalizePlatformName(node.getOnlinePlatform()));

        if (dto.getUpstreamNodeIds() != null && !dto.getUpstreamNodeIds().isEmpty()) {
            List<ChainNode> upstreamNodes = chainNodeRepository.findAllById(dto.getUpstreamNodeIds());
            validateNoCycle(null, upstreamNodes);
            node.setUpstreamNodes(upstreamNodes);
        }

        node = chainNodeRepository.save(node);

        if (dto.getSentencingSuggestion() != null) {
            SentencingSuggestion sentencing = DTOConverter.toEntity(dto.getSentencingSuggestion());
            sentencing.setChainNode(node);
            sentencingSuggestionRepository.save(sentencing);
        }

        return DTOConverter.toDTO(node);
    }

    @Transactional
    public ChainNodeDTO update(Long id, ChainNodeDTO dto) {
        ChainNode existing = chainNodeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("链条节点不存在，ID: " + id));

        existing.setRole(dto.getRole());
        existing.setActionTime(dto.getActionTime());
        existing.setActionLocation(dto.getActionLocation());
        existing.setActionDescription(dto.getActionDescription());
        existing.setOnlinePlatform(normalizePlatformName(dto.getOnlinePlatform()));
        existing.setOnlineStoreName(dto.getOnlineStoreName());
        existing.setTransactionDetails(dto.getTransactionDetails());
        existing.setRemark(dto.getRemark());

        if (dto.getPersonId() != null) {
            Person person = personRepository.findById(dto.getPersonId())
                    .orElseThrow(() -> new EntityNotFoundException("人员不存在，ID: " + dto.getPersonId()));
            existing.setPerson(person);
        }

        if (dto.getUpstreamNodeIds() != null) {
            List<ChainNode> upstreamNodes = chainNodeRepository.findAllById(dto.getUpstreamNodeIds());
            validateNoCycle(id, upstreamNodes);
            existing.setUpstreamNodes(upstreamNodes);
        }

        existing = chainNodeRepository.save(existing);
        return DTOConverter.toDTO(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!chainNodeRepository.existsById(id)) {
            throw new EntityNotFoundException("链条节点不存在，ID: " + id);
        }
        chainNodeRepository.deleteById(id);
    }

    @Transactional
    public SentencingSuggestionDTO setSentencingSuggestion(Long nodeId, SentencingSuggestionDTO dto) {
        ChainNode node = chainNodeRepository.findById(nodeId)
                .orElseThrow(() -> new EntityNotFoundException("链条节点不存在，ID: " + nodeId));

        List<String> deduplicatedAggravating = deduplicateFactors(dto.getAggravatingFactors());
        List<String> deduplicatedMitigating = deduplicateFactors(dto.getMitigatingFactors());

        SentencingSuggestion existing = node.getSentencingSuggestion();
        if (existing != null) {
            existing.setCharges(dto.getCharges());
            existing.setLegalBasis(dto.getLegalBasis());
            existing.setAggravatingFactors(deduplicatedAggravating);
            existing.setMitigatingFactors(deduplicatedMitigating);
            existing.setSuggestedFine(dto.getSuggestedFine());
            existing.setSuggestedPrisonTermMonths(dto.getSuggestedPrisonTermMonths());
            existing.setSentencingRecommendation(dto.getSentencingRecommendation());
            existing.setRemark(dto.getRemark());
            existing = sentencingSuggestionRepository.save(existing);
        } else {
            existing = DTOConverter.toEntity(dto);
            existing.setChainNode(node);
            existing.setAggravatingFactors(deduplicatedAggravating);
            existing.setMitigatingFactors(deduplicatedMitigating);
            existing = sentencingSuggestionRepository.save(existing);
        }

        return DTOConverter.toDTO(existing);
    }

    private List<String> deduplicateFactors(List<String> factors) {
        if (factors == null || factors.isEmpty()) {
            return new ArrayList<>();
        }
        return factors.stream()
                .distinct()
                .collect(Collectors.toList());
    }

    public ChainVisualizationDTO getChainVisualization(Long caseId) {
        CaseInfo caseInfo = caseInfoRepository.findById(caseId)
                .orElseThrow(() -> new EntityNotFoundException("案件不存在，ID: " + caseId));

        List<ChainNode> nodes = chainNodeRepository.findByCaseInfoIdWithUpstream(caseId);
        List<ChainNode> nodesWithDownstream = chainNodeRepository.findByCaseInfoIdWithDownstream(caseId);
        
        Map<Long, ChainNode> nodeMap = nodes.stream()
                .collect(Collectors.toMap(ChainNode::getId, Function.identity()));
        
        for (ChainNode node : nodesWithDownstream) {
            ChainNode existing = nodeMap.get(node.getId());
            if (existing != null) {
                existing.setDownstreamNodes(node.getDownstreamNodes());
            }
        }

        Map<NodeRole, List<ChainNode>> nodesByRole = nodes.stream()
                .collect(Collectors.groupingBy(ChainNode::getRole));

        ChainVisualizationDTO visualization = new ChainVisualizationDTO();
        visualization.setCaseId(caseId);
        visualization.setCaseNumber(caseInfo.getCaseNumber());
        visualization.setCaseName(caseInfo.getCaseName());

        List<ChainVisualizationDTO.Node> visNodes = new ArrayList<>();
        List<ChainVisualizationDTO.Link> visLinks = new ArrayList<>();
        List<ChainVisualizationDTO.BreakpointInfo> breakpoints = new ArrayList<>();

        Map<NodeRole, Integer> roleYCounter = new EnumMap<>(NodeRole.class);
        Set<Long> breakpointNodeIds = new HashSet<>();

        NodeRole[] roleOrder = {NodeRole.HUNTING, NodeRole.ACQUISITION, NodeRole.TRANSPORTATION, NodeRole.ONLINE_SALES};

        for (ChainNode node : nodes) {
            int x = DTOConverter.getNodeXPosition(node.getRole());
            int y = roleYCounter.getOrDefault(node.getRole(), 0) * 100 + 50;
            roleYCounter.put(node.getRole(), roleYCounter.getOrDefault(node.getRole(), 0) + 1);
            visNodes.add(DTOConverter.toVisualizationNode(node, x, y, false));

            if (node.getUpstreamNodes() != null) {
                for (ChainNode upstream : node.getUpstreamNodes()) {
                    ChainVisualizationDTO.Link link = new ChainVisualizationDTO.Link();
                    link.setSource(upstream.getId());
                    link.setTarget(node.getId());
                    
                    int upstreamRoleIndex = getRoleIndex(upstream.getRole(), roleOrder);
                    int currentRoleIndex = getRoleIndex(node.getRole(), roleOrder);
                    
                    if (currentRoleIndex - upstreamRoleIndex > 1) {
                        link.setIsBroken(true);
                        NodeRole missingRole = roleOrder[upstreamRoleIndex + 1];
                        link.setBrokenReason("缺少" + missingRole.getDescription() + "环节");
                        link.setDescription("断点（缺少" + missingRole.getDescription() + "）");
                        
                        breakpointNodeIds.add(upstream.getId());
                        breakpointNodeIds.add(node.getId());
                        
                        ChainVisualizationDTO.BreakpointInfo bpInfo = new ChainVisualizationDTO.BreakpointInfo();
                        bpInfo.setSourceNodeId(upstream.getId());
                        bpInfo.setSourceNodeName(upstream.getPerson() != null ? upstream.getPerson().getName() : "未知");
                        bpInfo.setSourceRole(upstream.getRole().getDescription());
                        bpInfo.setTargetNodeId(node.getId());
                        bpInfo.setTargetNodeName(node.getPerson() != null ? node.getPerson().getName() : "未知");
                        bpInfo.setTargetRole(node.getRole().getDescription());
                        bpInfo.setMissingRole(missingRole.getDescription());
                        bpInfo.setDescription("从" + upstream.getRole().getDescription() + "到" + node.getRole().getDescription() + "缺少" + missingRole.getDescription() + "环节");
                        breakpoints.add(bpInfo);
                    } else {
                        link.setIsBroken(false);
                        link.setDescription("流向");
                    }
                    visLinks.add(link);
                }
            }
        }

        for (ChainVisualizationDTO.Node visNode : visNodes) {
            if (breakpointNodeIds.contains(visNode.getId())) {
                visNode.setIsBreakpoint(true);
            }
        }

        visualization.setNodes(visNodes);
        visualization.setLinks(visLinks);
        visualization.setBreakpoints(breakpoints);
        return visualization;
    }

    private int getRoleIndex(NodeRole role, NodeRole[] roleOrder) {
        for (int i = 0; i < roleOrder.length; i++) {
            if (roleOrder[i] == role) {
                return i;
            }
        }
        return -1;
    }

    private void validateNoCycle(Long currentNodeId, List<ChainNode> upstreamNodes) {
        Set<Long> visited = new HashSet<>();
        for (ChainNode upstream : upstreamNodes) {
            if (hasCycle(upstream.getId(), currentNodeId, visited, new HashSet<>())) {
                throw new IllegalArgumentException("链条上下游关系存在循环，节点ID: " + upstream.getId());
            }
        }
    }

    private boolean hasCycle(Long startId, Long targetId, Set<Long> visited, Set<Long> path) {
        if (path.contains(startId)) {
            return false;
        }
        if (visited.contains(startId)) {
            return false;
        }
        if (targetId != null && startId.equals(targetId)) {
            return true;
        }
        visited.add(startId);
        path.add(startId);
        Optional<ChainNode> nodeOpt = chainNodeRepository.findById(startId);
        if (nodeOpt.isPresent()) {
            ChainNode node = nodeOpt.get();
            if (node.getUpstreamNodes() != null) {
                for (ChainNode upstream : node.getUpstreamNodes()) {
                    if (targetId != null && upstream.getId().equals(targetId)) {
                        return true;
                    }
                    if (hasCycle(upstream.getId(), targetId, visited, path)) {
                        return true;
                    }
                }
            }
        }
        path.remove(startId);
        return false;
    }

    private String normalizePlatformName(String platformName) {
        if (platformName == null) return null;
        return platformName.trim().toLowerCase().replaceAll("\\s+", "");
    }
}
