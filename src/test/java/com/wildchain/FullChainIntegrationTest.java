package com.wildchain;

import com.wildchain.dto.*;
import com.wildchain.entity.CaseInfo;
import com.wildchain.entity.ChainNode;
import com.wildchain.enums.*;
import com.wildchain.repository.*;
import com.wildchain.service.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Transactional
class FullChainIntegrationTest {

    @Autowired
    private CaseInfoService caseInfoService;

    @Autowired
    private CaseSpeciesService caseSpeciesService;

    @Autowired
    private PersonService personService;

    @Autowired
    private ChainNodeService chainNodeService;

    @Autowired
    private EcologicalCompensationService compensationService;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private CaseSpeciesRepository caseSpeciesRepository;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private ChainNodeRepository chainNodeRepository;

    @Autowired
    private SpeciesDisposalRepository speciesDisposalRepository;

    @Autowired
    private SentencingSuggestionRepository sentencingSuggestionRepository;

    @Autowired
    private EcologicalCompensationRepository compensationRepository;

    @Autowired
    private EntityManager entityManager;

    private static final String TEST_CASE_NUMBER = "TEST-" + System.currentTimeMillis();
    private static final String TEST_SPECIES = "穿山甲";
    private static final int TOTAL_QUANTITY = 12;
    private static final BigDecimal ASSESSED_VALUE = new BigDecimal("360000");

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private Long testCaseId;
    private Long testSpeciesId;
    private List<Long> testPersonIds = new ArrayList<>();
    private List<Long> testNodeIds = new ArrayList<>();
    private Long testCompensationId;

    @DynamicPropertySource
    static void dynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> 
            "jdbc:h2:mem:wildchain_test_" + UUID.randomUUID().toString().replace("-", "") 
            + ";DB_CLOSE_DELAY=-1;MODE=MySQL");
    }

    @BeforeEach
    void setUp() {
        testCaseId = null;
        testSpeciesId = null;
        testPersonIds.clear();
        testNodeIds.clear();
        testCompensationId = null;
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    @Order(1)
    @DisplayName("完整业务链路测试：案件登记→物种录入→链条串连→量刑建议→生态赔偿")
    void testFullBusinessChain() {
        // ==========================================
        // 第一步：登记案件
        // ==========================================
        CaseInfoDTO caseDTO = createCaseInfoDTO();
        CaseInfoDTO createdCase = caseInfoService.create(caseDTO);
        assertNotNull(createdCase.getId(), "案件ID不能为空");
        assertEquals(TEST_CASE_NUMBER, createdCase.getCaseNumber(), "案件编号不匹配");
        assertEquals(CaseStatus.UNDER_INVESTIGATION, createdCase.getStatus(), "案件状态不匹配");
        testCaseId = createdCase.getId();

        // ==========================================
        // 第二步：录入涉案物种及数量
        // ==========================================
        CaseSpeciesDTO speciesDTO = createCaseSpeciesDTO();
        CaseSpeciesDTO createdSpecies = caseSpeciesService.create(testCaseId, speciesDTO);
        assertNotNull(createdSpecies.getId(), "物种ID不能为空");
        assertEquals(TEST_SPECIES, createdSpecies.getSpeciesName(), "物种名称不匹配");
        assertEquals(TOTAL_QUANTITY, createdSpecies.getTotalQuantity(), "查获总数不匹配");
        assertEquals(0, createdSpecies.getDisposedQuantity(), "初始处置数量应为0");
        testSpeciesId = createdSpecies.getId();

        // 添加物种处置记录
        addSpeciesDisposals(testSpeciesId);
        flushAndClear();

        // 断言：物种处置累计不能超过查获总数
        CaseSpeciesDTO updatedSpecies = caseSpeciesService.findById(testSpeciesId);
        int totalDisposed = updatedSpecies.getDisposedQuantity();
        assertTrue(totalDisposed <= TOTAL_QUANTITY, 
            "处置数量(" + totalDisposed + ")不能超过查获总数(" + TOTAL_QUANTITY + ")");
        assertEquals(TOTAL_QUANTITY, totalDisposed, "所有物种应处置完毕");
        assertTrue(updatedSpecies.getQuantityBalanced(), "物种数量应平衡");
        assertEquals("已平账", updatedSpecies.getBalanceStatus(), "平衡状态应为已平账");

        // 异常场景测试：尝试添加超出总量的处置
        SpeciesDisposalDTO overDisposal = createDisposalDTO(DisposalType.CONFISCATED, 999);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> caseSpeciesService.addDisposal(testSpeciesId, overDisposal),
            "超出总量的处置应抛出异常");
        assertTrue(ex.getMessage().contains("超出查获总数"), "异常信息应包含超出提示");

        // ==========================================
        // 第三步：创建涉案人员
        // ==========================================
        String[] personNames = {"张三", "李四", "王五", "赵六"};
        String[] idNumbers = generateIdNumbers(personNames.length);
        
        for (int i = 0; i < personNames.length; i++) {
            PersonDTO personDTO = createPersonDTO(personNames[i], idNumbers[i]);
            PersonDTO createdPerson = personService.create(testCaseId, personDTO);
            assertNotNull(createdPerson.getId(), "人员ID不能为空");
            assertEquals(personNames[i], createdPerson.getName(), "人员姓名不匹配");
            testPersonIds.add(createdPerson.getId());
        }
        assertEquals(4, testPersonIds.size(), "应创建4名涉案人员");
        flushAndClear();

        // ==========================================
        // 第四步：串成猎捕→收购→运输→销售的链条节点
        // ==========================================
        NodeRole[] roleOrder = {
            NodeRole.HUNTING, 
            NodeRole.ACQUISITION, 
            NodeRole.TRANSPORTATION, 
            NodeRole.ONLINE_SALES
        };

        for (int i = 0; i < roleOrder.length; i++) {
            ChainNodeDTO nodeDTO = createChainNodeDTO(
                testPersonIds.get(i), 
                roleOrder[i], 
                i > 0 ? Collections.singletonList(testNodeIds.get(i - 1)) : null
            );
            ChainNodeDTO createdNode = chainNodeService.create(testCaseId, nodeDTO);
            assertNotNull(createdNode.getId(), "节点ID不能为空");
            assertEquals(roleOrder[i], createdNode.getRole(), "节点角色不匹配");
            assertEquals(testPersonIds.get(i), createdNode.getPersonId(), "人员关联不匹配");
            
            if (i > 0) {
                assertEquals(1, createdNode.getUpstreamNodeIds().size(), "应有1个上游节点");
                assertEquals(testNodeIds.get(i - 1), createdNode.getUpstreamNodeIds().get(0), "上游节点ID不匹配");
            }
            testNodeIds.add(createdNode.getId());
        }
        assertEquals(4, testNodeIds.size(), "应创建4个链条节点");
        flushAndClear();

        // 断言：链条上下游不能成环
        // 测试：更新第一个节点（猎捕），把它的上游设置为最后一个节点（销售）
        // 算法：从上游节点（销售）出发，沿上游链条找：销售→运输→收购→猎捕，找到了当前节点，形成环
        ChainNodeDTO updateDTO = new ChainNodeDTO();
        updateDTO.setId(testNodeIds.get(0));
        updateDTO.setPersonId(testPersonIds.get(0));
        updateDTO.setRole(NodeRole.HUNTING);
        updateDTO.setActionTime(LocalDateTime.now());
        updateDTO.setActionLocation("某省某市山区");
        updateDTO.setActionDescription("非法猎捕穿山甲");
        updateDTO.setUpstreamNodeIds(Collections.singletonList(testNodeIds.get(3)));  // 销售作为猎捕的上游

        IllegalArgumentException cycleEx = assertThrows(IllegalArgumentException.class,
            () -> chainNodeService.update(testNodeIds.get(0), updateDTO),
            "环形链条应抛出异常");
        assertTrue(cycleEx.getMessage().contains("循环"), "异常信息应包含循环提示，实际: " + cycleEx.getMessage());

        // ==========================================
        // 第五步：按节点行为生成量刑建议
        // ==========================================
        for (int i = 0; i < testNodeIds.size(); i++) {
            // 跳过节点2（运输），留着它测试重复情节去重功能
            if (i == 2) continue;
            
            SentencingSuggestionDTO sentencingDTO = createSentencingDTO(roleOrder[i]);
            SentencingSuggestionDTO createdSentencing = chainNodeService.setSentencingSuggestion(
                testNodeIds.get(i), sentencingDTO);
            assertNotNull(createdSentencing.getId(), "量刑建议ID不能为空");
            assertNotNull(createdSentencing.getCharges(), "罪名不能为空");
            
            // 断言：量刑情节不重复累加
            List<String> aggravatingFactors = createdSentencing.getAggravatingFactors();
            Set<String> uniqueFactors = new HashSet<>(aggravatingFactors);
            assertEquals(uniqueFactors.size(), aggravatingFactors.size(), 
                "从重处罚情节不应有重复，原始列表: " + aggravatingFactors + 
                ", 去重后: " + uniqueFactors);
            
            List<String> mitigatingFactors = createdSentencing.getMitigatingFactors();
            Set<String> uniqueMitigating = new HashSet<>(mitigatingFactors);
            assertEquals(uniqueMitigating.size(), mitigatingFactors.size(),
                "从轻处罚情节不应有重复，原始列表: " + mitigatingFactors +
                ", 去重后: " + uniqueMitigating);
        }

        // 验证：重复情节自动去重（使用节点2，它还没有量刑建议，所以是新增）
        SentencingSuggestionDTO duplicateDTO = createSentencingDTO(NodeRole.TRANSPORTATION);
        duplicateDTO.setAggravatingFactors(Arrays.asList(
            "情节严重", "情节严重", "数量巨大", "数量巨大"
        ));
        duplicateDTO.setMitigatingFactors(Arrays.asList(
            "自首", "自首", "认罪认罚"
        ));
        SentencingSuggestionDTO deduplicated = chainNodeService.setSentencingSuggestion(
            testNodeIds.get(2), duplicateDTO);
        assertEquals(2, deduplicated.getAggravatingFactors().size(), 
            "重复从重情节应自动去重，结果: " + deduplicated.getAggravatingFactors());
        assertEquals(2, deduplicated.getMitigatingFactors().size(),
            "重复从轻情节应自动去重，结果: " + deduplicated.getMitigatingFactors());
        flushAndClear();

        // ==========================================
        // 第六步：并入生态修复赔偿义务
        // ==========================================
        EcologicalCompensationDTO compensationDTO = createCompensationDTO();
        EcologicalCompensationDTO createdCompensation = compensationService.create(testCaseId, compensationDTO);
        assertNotNull(createdCompensation.getId(), "赔偿记录ID不能为空");
        assertEquals(testCaseId, createdCompensation.getCaseId(), "赔偿记录应关联到案件");
        testCompensationId = createdCompensation.getId();

        // 断言：赔偿义务和案件双向关联正确
        CaseInfoDTO caseDetail = caseInfoService.getCaseDetail(testCaseId);
        assertNotNull(caseDetail.getEcologicalCompensation(), "案件应关联赔偿记录");
        assertEquals(testCompensationId, caseDetail.getEcologicalCompensation().getId(), 
            "案件关联的赔偿记录ID不匹配");
        assertEquals(CompensationStatus.PENDING, caseDetail.getEcologicalCompensation().getStatus(),
            "赔偿状态应为待赔偿");

        // 双向关联验证
        EcologicalCompensationDTO foundCompensation = compensationService.findByCaseId(testCaseId);
        assertEquals(testCompensationId, foundCompensation.getId(), "查询到的赔偿ID不匹配");
        assertEquals(testCaseId, foundCompensation.getCaseId(), "赔偿记录的案件ID不匹配");

        // 异常场景：同一案件不能重复创建赔偿记录
        IllegalArgumentException dupEx = assertThrows(IllegalArgumentException.class,
            () -> compensationService.create(testCaseId, compensationDTO),
            "同一案件重复创建赔偿应抛出异常");
        assertTrue(dupEx.getMessage().contains("已存在生态赔偿记录"), "异常信息应包含已存在提示");
        flushAndClear();

        // ==========================================
        // 最终验证：完整数据一致性
        // ==========================================
        CaseInfoDTO finalCaseDetail = caseInfoService.getCaseDetail(testCaseId);
        assertEquals(1, finalCaseDetail.getSpeciesList().size(), "案件应有1个物种记录");
        assertEquals(4, finalCaseDetail.getPersons().size(), "案件应有4名涉案人员");
        assertEquals(4, finalCaseDetail.getChainNodes().size(), "案件应有4个链条节点");
        assertNotNull(finalCaseDetail.getEcologicalCompensation(), "案件应有生态赔偿记录");

        // 验证所有节点都有量刑建议
        for (ChainNodeDTO node : finalCaseDetail.getChainNodes()) {
            ChainNodeDTO nodeDetail = chainNodeService.findById(node.getId());
            assertNotNull(nodeDetail.getSentencingSuggestion(), 
                "节点 " + node.getRole() + " 应有量刑建议");
        }

        System.out.println("✅ 完整业务链路测试通过！");
    }

    @Test
    @Order(2)
    @DisplayName("边界测试：链路中间缺节点时的断点处理")
    void testBrokenChainDetection() {
        // 先创建基础数据
        CaseInfoDTO caseDTO = createCaseInfoDTO();
        caseDTO.setCaseNumber(TEST_CASE_NUMBER + "-BROKEN");
        CaseInfoDTO createdCase = caseInfoService.create(caseDTO);
        testCaseId = createdCase.getId();

        // 创建3名人员（跳过运输环节）
        PersonDTO p1 = personService.create(testCaseId, createPersonDTO("猎人甲", "110101199001011001"));
        PersonDTO p2 = personService.create(testCaseId, createPersonDTO("收购商乙", "110101199001011002"));
        PersonDTO p3 = personService.create(testCaseId, createPersonDTO("网店主丙", "110101199001011003"));
        testPersonIds.addAll(Arrays.asList(p1.getId(), p2.getId(), p3.getId()));

        // 创建节点：猎捕 → 收购 → 销售（跳过运输）
        ChainNodeDTO huntingNode = createChainNodeDTO(p1.getId(), NodeRole.HUNTING, null);
        ChainNodeDTO createdHunting = chainNodeService.create(testCaseId, huntingNode);
        testNodeIds.add(createdHunting.getId());

        ChainNodeDTO acquisitionNode = createChainNodeDTO(p2.getId(), NodeRole.ACQUISITION, 
            Collections.singletonList(createdHunting.getId()));
        ChainNodeDTO createdAcquisition = chainNodeService.create(testCaseId, acquisitionNode);
        testNodeIds.add(createdAcquisition.getId());

        // 直接从收购到销售，跳过运输，这会产生断点
        ChainNodeDTO salesNode = createChainNodeDTO(p3.getId(), NodeRole.ONLINE_SALES,
            Collections.singletonList(createdAcquisition.getId()));
        ChainNodeDTO createdSales = chainNodeService.create(testCaseId, salesNode);
        testNodeIds.add(createdSales.getId());
        flushAndClear();

        // 获取链条可视化数据，验证断点检测
        ChainVisualizationDTO visualization = chainNodeService.getChainVisualization(testCaseId);
        
        // 断言：检测到断点
        assertNotNull(visualization.getBreakpoints(), "断点列表不应为空");
        assertEquals(1, visualization.getBreakpoints().size(), "应检测到1个断点");

        ChainVisualizationDTO.BreakpointInfo breakpoint = visualization.getBreakpoints().get(0);
        assertEquals("收购", breakpoint.getSourceRole(), "断点起点应为收购环节");
        assertEquals("网络销售", breakpoint.getTargetRole(), "断点终点应为销售环节");
        assertEquals("运输", breakpoint.getMissingRole(), "缺失的环节应为运输");
        assertTrue(breakpoint.getDescription().contains("缺少运输环节"), 
            "断点描述应包含缺失环节信息");

        // 验证链接标记
        long brokenLinks = visualization.getLinks().stream()
            .filter(ChainVisualizationDTO.Link::getIsBroken)
            .count();
        assertEquals(1, brokenLinks, "应有1个被标记为断点的链接");

        // 验证节点标记
        long breakpointNodes = visualization.getNodes().stream()
            .filter(ChainVisualizationDTO.Node::getIsBreakpoint)
            .count();
        assertEquals(2, breakpointNodes, "应有2个节点被标记为断点相关");

        // 验证断点信息内容
        ChainVisualizationDTO.Link brokenLink = visualization.getLinks().stream()
            .filter(ChainVisualizationDTO.Link::getIsBroken)
            .findFirst().orElseThrow();
        assertEquals("缺少运输环节", brokenLink.getBrokenReason(), "断点原因描述不匹配");
        assertTrue(brokenLink.getDescription().contains("断点"), "链接描述应包含断点标识");

        System.out.println("✅ 断点检测测试通过！检测到缺失环节：" + breakpoint.getMissingRole());
    }

    @Test
    @Order(3)
    @DisplayName("边界测试：同一人在多节点的人数去重")
    void testPersonDeduplicationInMultipleNodes() {
        // 先创建基础数据
        CaseInfoDTO caseDTO = createCaseInfoDTO();
        caseDTO.setCaseNumber(TEST_CASE_NUMBER + "-DEDUPE");
        CaseInfoDTO createdCase = caseInfoService.create(caseDTO);
        testCaseId = createdCase.getId();

        // 创建2名人员，其中1人将参与多个节点
        PersonDTO multiRolePerson = personService.create(testCaseId, 
            createPersonDTO("多角色人", "110101199001012001"));
        PersonDTO singleRolePerson = personService.create(testCaseId,
            createPersonDTO("单角色人", "110101199001012002"));
        testPersonIds.add(multiRolePerson.getId());
        testPersonIds.add(singleRolePerson.getId());

        // 创建节点：
        // 多角色人：猎捕 + 运输
        // 单角色人：收购 + 销售
        ChainNodeDTO huntingNode = createChainNodeDTO(multiRolePerson.getId(), NodeRole.HUNTING, null);
        ChainNodeDTO createdHunting = chainNodeService.create(testCaseId, huntingNode);
        testNodeIds.add(createdHunting.getId());

        ChainNodeDTO acquisitionNode = createChainNodeDTO(singleRolePerson.getId(), NodeRole.ACQUISITION,
            Collections.singletonList(createdHunting.getId()));
        ChainNodeDTO createdAcquisition = chainNodeService.create(testCaseId, acquisitionNode);
        testNodeIds.add(createdAcquisition.getId());

        ChainNodeDTO transportNode = createChainNodeDTO(multiRolePerson.getId(), NodeRole.TRANSPORTATION,
            Collections.singletonList(createdAcquisition.getId()));
        ChainNodeDTO createdTransport = chainNodeService.create(testCaseId, transportNode);
        testNodeIds.add(createdTransport.getId());

        ChainNodeDTO salesNode = createChainNodeDTO(singleRolePerson.getId(), NodeRole.ONLINE_SALES,
            Collections.singletonList(createdTransport.getId()));
        ChainNodeDTO createdSales = chainNodeService.create(testCaseId, salesNode);
        testNodeIds.add(createdSales.getId());
        flushAndClear();

        // 验证：节点数4个，但实际人数只有2个
        List<ChainNodeDTO> allNodes = chainNodeService.findByCaseId(testCaseId);
        assertEquals(4, allNodes.size(), "应有4个链条节点");

        // 提取所有节点涉及的人员ID并去重
        Set<Long> uniquePersonIds = allNodes.stream()
            .map(ChainNodeDTO::getPersonId)
            .collect(Collectors.toSet());
        assertEquals(2, uniquePersonIds.size(), "去重后应有2名不同人员");

        // 验证：同一个人可以出现在多个节点
        List<Long> multiRoleNodeIds = allNodes.stream()
            .filter(n -> n.getPersonId().equals(multiRolePerson.getId()))
            .map(ChainNodeDTO::getId)
            .collect(Collectors.toList());
        assertEquals(2, multiRoleNodeIds.size(), "多角色人应出现在2个节点");

        List<NodeRole> multiRoleRoles = allNodes.stream()
            .filter(n -> n.getPersonId().equals(multiRolePerson.getId()))
            .map(ChainNodeDTO::getRole)
            .collect(Collectors.toList());
        assertTrue(multiRoleRoles.contains(NodeRole.HUNTING), "多角色人应包含猎捕角色");
        assertTrue(multiRoleRoles.contains(NodeRole.TRANSPORTATION), "多角色人应包含运输角色");

        // 通过人员ID查询节点，验证关联正确
        List<ChainNode> nodesForMultiRole = chainNodeRepository.findByPersonId(multiRolePerson.getId());
        assertEquals(2, nodesForMultiRole.size(), "按人员查询应返回2个节点");

        // 验证人员去重统计（案件详情中的人员列表是独立的）
        CaseInfoDTO caseDetail = caseInfoService.getCaseDetail(testCaseId);
        assertEquals(2, caseDetail.getPersons().size(), "案件关联的人员列表应有2人");
        assertEquals(4, caseDetail.getChainNodes().size(), "案件关联的节点列表应有4个");

        // 验证：人员基本信息只存储一份
        PersonDTO personDetail = personService.findById(multiRolePerson.getId());
        assertEquals("多角色人", personDetail.getName(), "人员信息应正确");

        // 为各节点添加量刑建议，验证独立计算
        for (Long nodeId : testNodeIds) {
            ChainNodeDTO node = chainNodeService.findById(nodeId);
            SentencingSuggestionDTO sentencing = createSentencingDTO(node.getRole());
            if (node.getPersonId().equals(multiRolePerson.getId()) && 
                node.getRole() == NodeRole.HUNTING) {
                sentencing.setSuggestedPrisonTermMonths(36);
                sentencing.setSuggestedFine(new BigDecimal("50000"));
            } else if (node.getPersonId().equals(multiRolePerson.getId()) &&
                node.getRole() == NodeRole.TRANSPORTATION) {
                sentencing.setSuggestedPrisonTermMonths(24);
                sentencing.setSuggestedFine(new BigDecimal("30000"));
            }
            chainNodeService.setSentencingSuggestion(nodeId, sentencing);
        }
        flushAndClear();

        // 验证同一人不同节点的量刑独立
        ChainNodeDTO huntingDetail = chainNodeService.findById(testNodeIds.get(0));
        ChainNodeDTO transportDetail = chainNodeService.findById(testNodeIds.get(2));
        assertNotEquals(
            huntingDetail.getSentencingSuggestion().getSuggestedPrisonTermMonths(),
            transportDetail.getSentencingSuggestion().getSuggestedPrisonTermMonths(),
            "同一人不同节点的量刑建议应独立计算"
        );

        System.out.println("✅ 多节点人数去重测试通过！4个节点去重后为2人");
    }

    @Test
    @Order(4)
    @DisplayName("边界测试：物种处置部分完成时的状态")
    void testPartialDisposalStatus() {
        CaseInfoDTO caseDTO = createCaseInfoDTO();
        caseDTO.setCaseNumber(TEST_CASE_NUMBER + "-PARTIAL");
        CaseInfoDTO createdCase = caseInfoService.create(caseDTO);
        testCaseId = createdCase.getId();

        CaseSpeciesDTO speciesDTO = createCaseSpeciesDTO();
        CaseSpeciesDTO createdSpecies = caseSpeciesService.create(testCaseId, speciesDTO);
        testSpeciesId = createdSpecies.getId();

        // 只处置部分
        SpeciesDisposalDTO partialDisposal = createDisposalDTO(DisposalType.SEIZED, 5);
        caseSpeciesService.addDisposal(testSpeciesId, partialDisposal);
        flushAndClear();

        CaseSpeciesDTO updatedSpecies = caseSpeciesService.findById(testSpeciesId);
        assertEquals(5, updatedSpecies.getDisposedQuantity(), "已处置数量应为5");
        assertEquals(7, updatedSpecies.getUnaccountedQuantity(), "未处置数量应为7");
        assertFalse(updatedSpecies.getQuantityBalanced(), "数量不应平衡");
        assertTrue(updatedSpecies.getHasAbnormality(), "应有异常标记");
        assertTrue(updatedSpecies.getAbnormalityDescription().contains("尚有 7 只"),
            "异常描述应包含待处置数量");

        System.out.println("✅ 部分处置状态测试通过！");
    }

    // ==========================================
    // 辅助方法：创建测试数据DTO
    // ==========================================

    private CaseInfoDTO createCaseInfoDTO() {
        CaseInfoDTO dto = new CaseInfoDTO();
        dto.setCaseNumber(TEST_CASE_NUMBER);
        dto.setCaseName("非法猎捕收购运输销售珍贵濒危野生动物案");
        dto.setCaseDescription("在某市破获一起跨区域非法猎捕、收购、运输、销售穿山甲的重大案件");
        dto.setFilingDate(LocalDate.now());
        dto.setStatus(CaseStatus.UNDER_INVESTIGATION);
        dto.setHandlingUnit("某市森林公安局");
        dto.setCaseHandler("张警官");
        return dto;
    }

    private CaseSpeciesDTO createCaseSpeciesDTO() {
        CaseSpeciesDTO dto = new CaseSpeciesDTO();
        dto.setSpeciesName(TEST_SPECIES);
        dto.setScientificName("Manis pentadactyla");
        dto.setProtectionLevel(ProtectionLevel.NATIONAL_LEVEL_1);
        dto.setTotalQuantity(TOTAL_QUANTITY);
        dto.setAssessedValue(ASSESSED_VALUE);
        dto.setValueBasis("《野生动物价值评估标准》");
        dto.setRemark("活体8只，死体4只");
        return dto;
    }

    private void addSpeciesDisposals(Long speciesId) {
        // 扣押 5 只活体
        caseSpeciesService.addDisposal(speciesId, createDisposalDTO(DisposalType.SEIZED, 5));
        
        // 死亡 4 只
        SpeciesDisposalDTO deadDisposal = createDisposalDTO(DisposalType.DEAD, 4);
        deadDisposal.setDeathReason("运输途中窒息死亡");
        caseSpeciesService.addDisposal(speciesId, deadDisposal);
        
        // 放生 2 只
        SpeciesDisposalDTO releasedDisposal = createDisposalDTO(DisposalType.RELEASED, 2);
        releasedDisposal.setDisposalLocation("某自然保护区");
        releasedDisposal.setReleaseDate(LocalDate.now().plusDays(1));
        caseSpeciesService.addDisposal(speciesId, releasedDisposal);
        
        // 移交鉴定 1 只
        SpeciesDisposalDTO transferredDisposal = createDisposalDTO(DisposalType.TRANSFERRED_FOR_IDENTIFICATION, 1);
        transferredDisposal.setReceivingUnit("某野生动物鉴定中心");
        caseSpeciesService.addDisposal(speciesId, transferredDisposal);
    }

    private SpeciesDisposalDTO createDisposalDTO(DisposalType type, int quantity) {
        SpeciesDisposalDTO dto = new SpeciesDisposalDTO();
        dto.setDisposalType(type);
        dto.setQuantity(quantity);
        dto.setDisposalDate(LocalDate.now());
        dto.setDisposalLocation("某市森林公安局");
        dto.setHandler("李警官");
        dto.setVoucherNumber("CZ-" + System.currentTimeMillis());
        return dto;
    }

    private PersonDTO createPersonDTO(String name, String idNumber) {
        PersonDTO dto = new PersonDTO();
        dto.setName(name);
        dto.setIdNumber(idNumber);
        dto.setGender("男");
        dto.setBirthDate(LocalDate.of(1985 + (int)(Math.random() * 10), 1, 1));
        dto.setAddress("某市某区某街道");
        dto.setPhone("13800138000");
        dto.setCriminalRecord(name.contains("多") ? "2018年因非法狩猎罪被判处有期徒刑6个月" : "无");
        return dto;
    }

    private String[] generateIdNumbers(int count) {
        String[] numbers = new String[count];
        long base = 110101199001010000L + System.currentTimeMillis() % 10000;
        for (int i = 0; i < count; i++) {
            numbers[i] = String.valueOf(base + i * 100);
        }
        return numbers;
    }

    private ChainNodeDTO createChainNodeDTO(Long personId, NodeRole role, List<Long> upstreamNodeIds) {
        ChainNodeDTO dto = new ChainNodeDTO();
        dto.setPersonId(personId);
        dto.setRole(role);
        dto.setActionTime(LocalDateTime.now().minusDays(30 + (int)(Math.random() * 30)));
        dto.setActionLocation(getActionLocationByRole(role));
        dto.setActionDescription(getActionDescriptionByRole(role));
        
        if (role == NodeRole.ONLINE_SALES) {
            dto.setOnlinePlatform("taobao");
            dto.setOnlineStoreName("野生动物特产店");
            dto.setTransactionDetails("累计销售穿山甲制品价值约50万元");
        }
        
        dto.setUpstreamNodeIds(upstreamNodeIds);
        return dto;
    }

    private String getActionLocationByRole(NodeRole role) {
        return switch (role) {
            case HUNTING -> "某省某市山区";
            case ACQUISITION -> "某省某市农贸市场";
            case TRANSPORTATION -> "某省某市高速路口";
            case ONLINE_SALES -> "某省某市某小区";
        };
    }

    private String getActionDescriptionByRole(NodeRole role) {
        return switch (role) {
            case HUNTING -> "使用自制猎夹在山区非法猎捕穿山甲12只";
            case ACQUISITION -> "以每只2万元的价格收购穿山甲12只";
            case TRANSPORTATION -> "使用改装面包车将穿山甲从猎捕地运往销售地";
            case ONLINE_SALES -> "通过网络平台以每只5万元的价格销售穿山甲及其制品";
        };
    }

    private SentencingSuggestionDTO createSentencingDTO(NodeRole role) {
        SentencingSuggestionDTO dto = new SentencingSuggestionDTO();
        
        dto.setCharges(getChargesByRole(role));
        dto.setLegalBasis(getLegalBasisByRole(role));
        
        dto.setAggravatingFactors(Arrays.asList(
            "情节严重",
            "数量巨大",
            "非法获利数额较大"
        ));
        
        dto.setMitigatingFactors(Arrays.asList(
            "自愿认罪认罚",
            "积极配合调查"
        ));
        
        dto.setSuggestedFine(getSuggestedFineByRole(role));
        dto.setSuggestedPrisonTermMonths(getSuggestedPrisonTermByRole(role));
        dto.setSentencingRecommendation(getSentencingRecommendationByRole(role));
        
        return dto;
    }

    private String getChargesByRole(NodeRole role) {
        return switch (role) {
            case HUNTING -> "危害珍贵、濒危野生动物罪";
            case ACQUISITION -> "危害珍贵、濒危野生动物罪";
            case TRANSPORTATION -> "危害珍贵、濒危野生动物罪";
            case ONLINE_SALES -> "危害珍贵、濒危野生动物罪、非法利用信息网络罪";
        };
    }

    private String getLegalBasisByRole(NodeRole role) {
        return switch (role) {
            case HUNTING -> "《中华人民共和国刑法》第三百四十一条第一款";
            case ACQUISITION -> "《中华人民共和国刑法》第三百四十一条第一款";
            case TRANSPORTATION -> "《中华人民共和国刑法》第三百四十一条第一款";
            case ONLINE_SALES -> "《中华人民共和国刑法》第三百四十一条第一款、第二百八十七条之一";
        };
    }

    private BigDecimal getSuggestedFineByRole(NodeRole role) {
        return switch (role) {
            case HUNTING -> new BigDecimal("80000");
            case ACQUISITION -> new BigDecimal("100000");
            case TRANSPORTATION -> new BigDecimal("60000");
            case ONLINE_SALES -> new BigDecimal("150000");
        };
    }

    private Integer getSuggestedPrisonTermByRole(NodeRole role) {
        return switch (role) {
            case HUNTING -> 48;
            case ACQUISITION -> 60;
            case TRANSPORTATION -> 36;
            case ONLINE_SALES -> 72;
        };
    }

    private String getSentencingRecommendationByRole(NodeRole role) {
        return switch (role) {
            case HUNTING -> "建议判处有期徒刑四年，并处罚金人民币八万元";
            case ACQUISITION -> "建议判处有期徒刑五年，并处罚金人民币十万元";
            case TRANSPORTATION -> "建议判处有期徒刑三年，并处罚金人民币六万元";
            case ONLINE_SALES -> "建议判处有期徒刑六年，并处罚金人民币十五万元";
        };
    }

    private EcologicalCompensationDTO createCompensationDTO() {
        EcologicalCompensationDTO dto = new EcologicalCompensationDTO();
        dto.setDamageDescription("非法猎捕、交易国家一级保护动物穿山甲12只，对野生动物资源和生态环境造成严重破坏");
        dto.setAssessedDamageAmount(new BigDecimal("360000"));
        dto.setAssessmentBasis("《环境损害鉴定评估规范》、《野生动物价值评估标准》");
        dto.setRestorationPlan("1. 开展穿山甲栖息地生态修复工程；2. 建立野生动物监测站点；3. 开展生态保护宣传教育");
        dto.setRestorationMethod("人工辅助自然恢复+异地补植+资源监测");
        dto.setRestorationDeadline(LocalDate.now().plusYears(3));
        dto.setRequiredCompensationAmount(new BigDecimal("360000"));
        dto.setPaidCompensationAmount(BigDecimal.ZERO);
        dto.setStatus(CompensationStatus.PENDING);
        dto.setSupervisionUnit("某市自然资源局、某市生态环境局");
        dto.setRestorationProgress("尚未开始");
        return dto;
    }
}
