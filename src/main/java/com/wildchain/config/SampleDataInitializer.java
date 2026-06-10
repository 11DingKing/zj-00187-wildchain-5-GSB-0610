package com.wildchain.config;

import com.wildchain.entity.*;
import com.wildchain.enums.*;
import com.wildchain.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
@Profile("!test")
public class SampleDataInitializer implements CommandLineRunner {

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Override
    public void run(String... args) {
        if (caseInfoRepository.count() == 0) {
            initCase1_QuailHunting();
            initCase2_PythonTrading();
            initCase3_MultipleSpecies();
            initCase4_UnbalancedDemo();
            System.out.println("========================================");
            System.out.println("示例数据初始化完成！");
            System.out.println("共创建 4 条完整案件链条");
            System.out.println("包含 1 条平账异常演示案件");
            System.out.println("API 文档地址: http://localhost:8080/swagger-ui.html");
            System.out.println("========================================");
        }
    }

    @Transactional
    public void initCase1_QuailHunting() {
        CaseInfo case1 = new CaseInfo();
        case1.setCaseNumber("AH-2024-001");
        case1.setCaseName("王某等人非法猎捕、收购、销售野生鹌鹑案");
        case1.setCaseDescription("2024年1月至3月期间，王某伙同他人在安徽省某县境内，使用夜间照明、网捕等方式非法猎捕野生鹌鹑共计2356只，后经收购、运输、网络销售等环节，将野生鹌鹑销往全国多个省市。");
        case1.setFilingDate(LocalDate.of(2024, 3, 15));
        case1.setStatus(CaseStatus.ON_TRIAL);
        case1.setHandlingUnit("安徽省森林公安局");
        case1.setCaseHandler("李明、张伟");
        case1 = caseInfoRepository.save(case1);

        CaseSpecies quail = new CaseSpecies();
        quail.setCaseInfo(case1);
        quail.setSpeciesName("野生鹌鹑");
        quail.setScientificName("Coturnix japonica");
        quail.setProtectionLevel(ProtectionLevel.PROTECTED_TERRITORY);
        quail.setTotalQuantity(2356);
        quail.setAssessedValue(new BigDecimal("117800"));
        quail.setValueBasis("《陆生野生动物基准价值标准目录》，每只基准价值50元");
        quail.setRemark("三有保护动物，即有益的、有重要经济价值的、有科学研究价值的陆生野生动物");
        case1.getSpeciesList().add(quail);

        SpeciesDisposal d1 = new SpeciesDisposal();
        d1.setCaseSpecies(quail);
        d1.setDisposalType(DisposalType.SEIZED);
        d1.setQuantity(1256);
        d1.setDisposalDate(LocalDate.of(2024, 3, 16));
        d1.setDisposalLocation("安徽省森林公安局物证中心");
        d1.setHandler("张伟");
        d1.setVoucherNumber("KZ-AH-2024-0316-001");
        quail.getDisposals().add(d1);

        SpeciesDisposal d2 = new SpeciesDisposal();
        d2.setCaseSpecies(quail);
        d2.setDisposalType(DisposalType.RELEASED);
        d2.setQuantity(800);
        d2.setDisposalDate(LocalDate.of(2024, 3, 20));
        d2.setDisposalLocation("安徽省某国家级自然保护区");
        d2.setReleaseDate(LocalDate.of(2024, 3, 20));
        d2.setHandler("李明");
        d2.setVoucherNumber("FS-AH-2024-0320-001");
        d2.setRemark("经野生动物救护中心检查健康后放生");
        quail.getDisposals().add(d2);

        SpeciesDisposal d3 = new SpeciesDisposal();
        d3.setCaseSpecies(quail);
        d3.setDisposalType(DisposalType.DEAD);
        d3.setQuantity(300);
        d3.setDisposalDate(LocalDate.of(2024, 3, 18));
        d3.setDisposalLocation("安徽省森林公安局");
        d3.setHandler("张伟");
        d3.setVoucherNumber("SW-AH-2024-0318-001");
        d3.setDeathReason("猎捕及运输过程中挤压、缺氧死亡");
        d3.setRemark("已作无害化处理");
        quail.getDisposals().add(d3);

        Person p1 = new Person();
        p1.setCaseInfo(case1);
        p1.setName("王某");
        p1.setIdNumber("340101198501011234");
        p1.setGender("男");
        p1.setBirthDate(LocalDate.of(1985, 1, 1));
        p1.setAddress("安徽省合肥市蜀山区");
        p1.setPhone("13800138001");
        p1.setCriminalRecord("2018年因盗窃罪被判处有期徒刑6个月");
        p1.setRemark("主犯，组织者");
        case1.getPersons().add(p1);

        Person p2 = new Person();
        p2.setCaseInfo(case1);
        p2.setName("李某");
        p2.setIdNumber("340101199002022345");
        p2.setGender("男");
        p2.setBirthDate(LocalDate.of(1990, 2, 2));
        p2.setAddress("安徽省淮南市田家庵区");
        p2.setPhone("13800138002");
        p2.setRemark("直接参与猎捕");
        case1.getPersons().add(p2);

        Person p3 = new Person();
        p3.setCaseInfo(case1);
        p3.setName("张某");
        p3.setIdNumber("340101198803033456");
        p3.setGender("男");
        p3.setBirthDate(LocalDate.of(1988, 3, 3));
        p3.setAddress("安徽省蚌埠市蚌山区");
        p3.setPhone("13800138003");
        p3.setRemark("收购中间商");
        case1.getPersons().add(p3);

        Person p4 = new Person();
        p4.setCaseInfo(case1);
        p4.setName("刘某");
        p4.setIdNumber("340101199204044567");
        p4.setGender("男");
        p4.setBirthDate(LocalDate.of(1992, 4, 4));
        p4.setAddress("安徽省滁州市琅琊区");
        p4.setPhone("13800138004");
        p4.setRemark("运输环节");
        case1.getPersons().add(p4);

        Person p5 = new Person();
        p5.setCaseInfo(case1);
        p5.setName("陈某");
        p5.setIdNumber("340101199505055678");
        p5.setGender("男");
        p5.setBirthDate(LocalDate.of(1995, 5, 5));
        p5.setAddress("浙江省杭州市西湖区");
        p5.setPhone("13800138005");
        p5.setCriminalRecord("2020年因非法经营罪被判处拘役3个月");
        p5.setRemark("网络销售，淘宝店铺经营者");
        case1.getPersons().add(p5);

        ChainNode node1 = new ChainNode();
        node1.setCaseInfo(case1);
        node1.setPerson(p1);
        node1.setRole(NodeRole.HUNTING);
        node1.setActionTime(LocalDateTime.of(2024, 1, 15, 22, 0));
        node1.setActionLocation("安徽省某县XX乡XX村农田");
        node1.setActionDescription("王某组织李某等人，使用强光手电照射、捕网捕捉等方式，多次在夜间猎捕野生鹌鹑。王某负责提供工具、车辆，组织协调，分得赃款40%。");
        case1.getChainNodes().add(node1);

        ChainNode node2 = new ChainNode();
        node2.setCaseInfo(case1);
        node2.setPerson(p2);
        node2.setRole(NodeRole.HUNTING);
        node2.setActionTime(LocalDateTime.of(2024, 1, 15, 22, 30));
        node2.setActionLocation("安徽省某县XX乡XX村农田");
        node2.setActionDescription("李某直接参与猎捕，使用捕网捕捉野生鹌鹑，先后参与12次猎捕活动，共计猎捕鹌鹑约500只，分得赃款30%。");
        node2.getUpstreamNodes().add(node1);
        case1.getChainNodes().add(node2);

        ChainNode node3 = new ChainNode();
        node3.setCaseInfo(case1);
        node3.setPerson(p3);
        node3.setRole(NodeRole.ACQUISITION);
        node3.setActionTime(LocalDateTime.of(2024, 1, 16, 8, 0));
        node3.setActionLocation("安徽省某县XX镇张某家中");
        node3.setActionDescription("张某以每只30元的价格，从王某、李某处收购野生鹌鹑共计2356只，总价70680元。张某在当地有固定收购点，专门收购野生动物转手牟利。");
        node3.getUpstreamNodes().add(node1);
        node3.getUpstreamNodes().add(node2);
        case1.getChainNodes().add(node3);

        ChainNode node4 = new ChainNode();
        node4.setCaseInfo(case1);
        node4.setPerson(p4);
        node4.setRole(NodeRole.TRANSPORTATION);
        node4.setActionTime(LocalDateTime.of(2024, 1, 17, 6, 0));
        node4.setActionLocation("安徽省蚌埠市至浙江省杭州市高速路");
        node4.setActionDescription("刘某驾驶厢式货车，使用伪装的禽笼包装，将2356只野生鹌鹑从蚌埠运输至杭州，收取运费8000元。刘某明知运输的是非法猎捕的野生动物。");
        node4.getUpstreamNodes().add(node3);
        case1.getChainNodes().add(node4);

        ChainNode node5 = new ChainNode();
        node5.setCaseInfo(case1);
        node5.setPerson(p5);
        node5.setRole(NodeRole.ONLINE_SALES);
        node5.setActionTime(LocalDateTime.of(2024, 1, 18, 10, 0));
        node5.setActionLocation("浙江省杭州市陈某租住屋");
        node5.setOnlinePlatform("淘宝");
        node5.setOnlineStoreName("野味特产直销店");
        node5.setActionDescription("陈某通过淘宝店铺'野味特产直销店'，以每只80-120元的价格将野生鹌鹑销往全国多个省市，共计销售2356只，销售金额约25万元。");
        node5.setTransactionDetails("淘宝订单记录显示，2024年1月至3月期间，该店铺共计完成野生动物交易订单521笔，涉及全国27个省市，交易金额累计253,480元。");
        node5.getUpstreamNodes().add(node4);
        case1.getChainNodes().add(node5);

        SentencingSuggestion s1 = new SentencingSuggestion();
        s1.setChainNode(node1);
        s1.setCharges("非法猎捕陆生野生动物罪");
        s1.setLegalBasis("《中华人民共和国刑法》第三百四十一条第一款、《最高人民法院关于审理破坏野生动物资源刑事案件具体应用法律若干问题的解释》");
        s1.setAggravatingFactors(Arrays.asList("犯罪集团首要分子", "多次作案，数量巨大", "有犯罪前科", "非法获利数额较大"));
        s1.setMitigatingFactors(Arrays.asList("如实供述罪行"));
        s1.setSuggestedPrisonTermMonths(48);
        s1.setSuggestedFine(new BigDecimal("50000"));
        s1.setSentencingRecommendation("建议判处有期徒刑四年，并处罚金人民币五万元");
        node1.setSentencingSuggestion(s1);

        SentencingSuggestion s2 = new SentencingSuggestion();
        s2.setChainNode(node2);
        s2.setCharges("非法猎捕陆生野生动物罪");
        s2.setLegalBasis("《中华人民共和国刑法》第三百四十一条第一款");
        s2.setAggravatingFactors(Arrays.asList("多次参与猎捕", "涉案数量较大"));
        s2.setMitigatingFactors(Arrays.asList("如实供述罪行", "自愿认罪认罚", "系从犯"));
        s2.setSuggestedPrisonTermMonths(24);
        s2.setSuggestedFine(new BigDecimal("20000"));
        s2.setSentencingRecommendation("建议判处有期徒刑二年，并处罚金人民币二万元");
        node2.setSentencingSuggestion(s2);

        SentencingSuggestion s3 = new SentencingSuggestion();
        s3.setChainNode(node3);
        s3.setCharges("非法收购陆生野生动物罪");
        s3.setLegalBasis("《中华人民共和国刑法》第三百四十一条第一款");
        s3.setAggravatingFactors(Arrays.asList("专门从事野生动物收购牟利", "收购数量巨大"));
        s3.setMitigatingFactors(Arrays.asList("如实供述罪行", "积极退赃"));
        s3.setSuggestedPrisonTermMonths(36);
        s3.setSuggestedFine(new BigDecimal("30000"));
        s3.setSentencingRecommendation("建议判处有期徒刑三年，并处罚金人民币三万元");
        node3.setSentencingSuggestion(s3);

        SentencingSuggestion s4 = new SentencingSuggestion();
        s4.setChainNode(node4);
        s4.setCharges("非法运输陆生野生动物罪");
        s4.setLegalBasis("《中华人民共和国刑法》第三百四十一条第一款");
        s4.setAggravatingFactors(Arrays.asList("明知是非法猎捕的野生动物仍予以运输"));
        s4.setMitigatingFactors(Arrays.asList("如实供述罪行", "系从犯", "自愿认罪认罚"));
        s4.setSuggestedPrisonTermMonths(18);
        s4.setSuggestedFine(new BigDecimal("15000"));
        s4.setSentencingRecommendation("建议判处有期徒刑一年六个月，并处罚金人民币一万五千元");
        node4.setSentencingSuggestion(s4);

        SentencingSuggestion s5 = new SentencingSuggestion();
        s5.setChainNode(node5);
        s5.setCharges("非法出售陆生野生动物罪、非法利用信息网络罪");
        s5.setLegalBasis("《中华人民共和国刑法》第三百四十一条第一款、第二百八十七条之一");
        s5.setAggravatingFactors(Arrays.asList("利用网络公开销售野生动物", "销售范围广，数量巨大", "有犯罪前科", "非法获利数额巨大"));
        s5.setMitigatingFactors(Arrays.asList("如实供述罪行"));
        s5.setSuggestedPrisonTermMonths(42);
        s5.setSuggestedFine(new BigDecimal("80000"));
        s5.setSentencingRecommendation("建议数罪并罚，判处有期徒刑三年六个月，并处罚金人民币八万元");
        node5.setSentencingSuggestion(s5);

        EcologicalCompensation ec1 = new EcologicalCompensation();
        ec1.setCaseInfo(case1);
        ec1.setDamageDescription("非法猎捕2356只野生鹌鹑，破坏当地农田生态系统平衡，导致害虫天敌减少，影响农业生态安全。野生鹌鹑作为'三有'保护动物，在控制农田害虫、维护生态平衡方面具有重要作用。");
        ec1.setAssessedDamageAmount(new BigDecimal("235600"));
        ec1.setAssessmentBasis("根据《生态环境损害鉴定评估技术指南 总纲》，按基准价值的2倍计算生态服务功能损失");
        ec1.setRestorationPlan("1. 在猎捕区域开展野生鹌鹑种群恢复工程，人工繁育并放生野生鹌鹑5000只；2. 建立长期监测点，对当地野生鹌鹑种群数量进行为期3年的监测；3. 开展生态保护宣传教育活动。");
        ec1.setRestorationMethod("人工繁育放归+栖息地恢复+种群监测");
        ec1.setRestorationDeadline(LocalDate.of(2027, 12, 31));
        ec1.setRequiredCompensationAmount(new BigDecimal("235600"));
        ec1.setPaidCompensationAmount(new BigDecimal("100000"));
        ec1.setStatus(CompensationStatus.PARTIAL);
        ec1.setLastPaymentDate(LocalDate.of(2024, 6, 1));
        ec1.setSupervisionUnit("安徽省生态环境厅、安徽省林业局");
        ec1.setRestorationProgress("已完成第一批1000只人工繁育鹌鹑放归，建立监测点3个");
        case1.setEcologicalCompensation(ec1);

        ConfiscatedItem ci1 = new ConfiscatedItem();
        ci1.setCaseInfo(case1);
        ci1.setItemName("非法销售赃款");
        ci1.setCategory(ConfiscatedItemCategory.STOLEN_MONEY);
        ci1.setAssessedValue(new BigDecimal("253480"));
        ci1.setQuantity(1);
        ci1.setQuantityUnit("元");
        ci1.setSeizureDate(LocalDate.of(2024, 3, 16));
        ci1.setDisposalMethod(ConfiscatedDisposalMethod.HAND_OVER_TO_STATE);
        ci1.setDisposalStatus(ConfiscatedDisposalStatus.COMPLETED);
        ci1.setDisposalDate(LocalDate.of(2024, 4, 10));
        ci1.setHandler("李明");
        ci1.setDisposalRemark("已全额上缴国库，缴款凭证号：JK-AH-2024-0410-001");
        case1.getConfiscatedItems().add(ci1);

        ConfiscatedItem ci2 = new ConfiscatedItem();
        ci2.setCaseInfo(case1);
        ci2.setItemName("捕鸟网");
        ci2.setCategory(ConfiscatedItemCategory.CRIME_TOOL);
        ci2.setAssessedValue(new BigDecimal("3000"));
        ci2.setQuantity(15);
        ci2.setQuantityUnit("张");
        ci2.setSeizureDate(LocalDate.of(2024, 3, 16));
        ci2.setDisposalMethod(ConfiscatedDisposalMethod.LEGAL_DESTRUCTION);
        ci2.setDisposalStatus(ConfiscatedDisposalStatus.PROCESSING);
        ci2.setHandler("张伟");
        ci2.setDisposalRemark("待集中销毁，已联系环保部门协调销毁地点");
        case1.getConfiscatedItems().add(ci2);

        ConfiscatedItem ci3 = new ConfiscatedItem();
        ci3.setCaseInfo(case1);
        ci3.setItemName("强光头灯");
        ci3.setCategory(ConfiscatedItemCategory.CRIME_TOOL);
        ci3.setAssessedValue(new BigDecimal("2400"));
        ci3.setQuantity(8);
        ci3.setQuantityUnit("个");
        ci3.setSeizureDate(LocalDate.of(2024, 3, 16));
        ci3.setDisposalStatus(ConfiscatedDisposalStatus.PENDING);
        case1.getConfiscatedItems().add(ci3);

        ConfiscatedItem ci4 = new ConfiscatedItem();
        ci4.setCaseInfo(case1);
        ci4.setItemName("非法运输车辆（厢式货车");
        ci4.setCategory(ConfiscatedItemCategory.CRIME_TOOL);
        ci4.setAssessedValue(new BigDecimal("85000"));
        ci4.setQuantity(1);
        ci4.setQuantityUnit("辆");
        ci4.setSeizureDate(LocalDate.of(2024, 3, 17));
        ci4.setDisposalMethod(ConfiscatedDisposalMethod.TRANSFER_AUCTION);
        ci4.setDisposalStatus(ConfiscatedDisposalStatus.PROCESSING);
        ci4.setHandler("李明");
        ci4.setDisposalRemark("已移送拍卖程序进行中，评估已完成，等待拍卖公告发布");
        case1.getConfiscatedItems().add(ci4);

        ConfiscatedItem ci5 = new ConfiscatedItem();
        ci5.setCaseInfo(case1);
        ci5.setItemName("冷冻野生鹌鹑肉制品");
        ci5.setCategory(ConfiscatedItemCategory.WILDLIFE_PRODUCT);
        ci5.setAssessedValue(new BigDecimal("15000"));
        ci5.setQuantity(300);
        ci5.setQuantityUnit("只");
        ci5.setSeizureDate(LocalDate.of(2024, 3, 16));
        ci5.setDisposalMethod(ConfiscatedDisposalMethod.LEGAL_DESTRUCTION);
        ci5.setDisposalStatus(ConfiscatedDisposalStatus.COMPLETED);
        ci5.setDisposalDate(LocalDate.of(2024, 3, 25));
        ci5.setHandler("张伟");
        ci5.setDisposalRemark("已进行高温焚烧销毁，销毁过程全程录像，有见证");
        case1.getConfiscatedItems().add(ci5);

        caseInfoRepository.save(case1);
    }

    @Transactional
    public void initCase2_PythonTrading() {
        CaseInfo case2 = new CaseInfo();
        case2.setCaseNumber("YN-2024-056");
        case2.setCaseName("黄某等人非法收购、运输、出售国家重点保护野生动物案");
        case2.setCaseDescription("2023年6月至12月，黄某等人在云南省边境地区，非法收购野生缅甸蟒，通过网络联系买家，利用快递渠道运输，将国家二级保护动物缅甸蟒销往全国多个城市。");
        case2.setFilingDate(LocalDate.of(2023, 12, 20));
        case2.setStatus(CaseStatus.PROSECUTING);
        case2.setHandlingUnit("云南省西双版纳州森林公安局");
        case2.setCaseHandler("王警官、李警官");
        case2 = caseInfoRepository.save(case2);

        CaseSpecies python = new CaseSpecies();
        python.setCaseInfo(case2);
        python.setSpeciesName("缅甸蟒");
        python.setScientificName("Python bivittatus");
        python.setProtectionLevel(ProtectionLevel.NATIONAL_LEVEL_2);
        python.setTotalQuantity(36);
        python.setAssessedValue(new BigDecimal("180000"));
        python.setValueBasis("《陆生野生动物基准价值标准目录》，每只基准价值5000元，国家二级保护动物按5倍计算");
        python.setRemark("国家二级保护动物，列入《濒危野生动植物种国际贸易公约》附录II");
        case2.getSpeciesList().add(python);

        SpeciesDisposal pd1 = new SpeciesDisposal();
        pd1.setCaseSpecies(python);
        pd1.setDisposalType(DisposalType.SEIZED);
        pd1.setQuantity(12);
        pd1.setDisposalDate(LocalDate.of(2023, 12, 21));
        pd1.setDisposalLocation("西双版纳州野生动物救护中心");
        pd1.setHandler("王警官");
        pd1.setVoucherNumber("KZ-YN-2023-1221-001");
        python.getDisposals().add(pd1);

        SpeciesDisposal pd2 = new SpeciesDisposal();
        pd2.setCaseSpecies(python);
        pd2.setDisposalType(DisposalType.RELEASED);
        pd2.setQuantity(20);
        pd2.setDisposalDate(LocalDate.of(2024, 1, 10));
        pd2.setDisposalLocation("云南西双版纳国家级自然保护区");
        pd2.setReleaseDate(LocalDate.of(2024, 1, 10));
        pd2.setHandler("李警官");
        pd2.setVoucherNumber("FS-YN-2024-0110-001");
        pd2.setRemark("经救护中心检疫合格，放归自然保护区");
        python.getDisposals().add(pd2);

        SpeciesDisposal pd3 = new SpeciesDisposal();
        pd3.setCaseSpecies(python);
        pd3.setDisposalType(DisposalType.DEAD);
        pd3.setQuantity(4);
        pd3.setDisposalDate(LocalDate.of(2023, 12, 25));
        pd3.setDisposalLocation("西双版纳州野生动物救护中心");
        pd3.setHandler("王警官");
        pd3.setVoucherNumber("SW-YN-2023-1225-001");
        pd3.setDeathReason("长途运输过程中挤压、应激反应死亡");
        pd3.setRemark("已作无害化处理");
        python.getDisposals().add(pd3);

        Person p1 = new Person();
        p1.setCaseInfo(case2);
        p1.setName("黄某");
        p1.setIdNumber("532801198801011234");
        p1.setGender("男");
        p1.setBirthDate(LocalDate.of(1988, 1, 1));
        p1.setAddress("云南省西双版纳州景洪市");
        p1.setPhone("13900139001");
        p1.setCriminalRecord("2015年因走私珍贵动物制品罪被判处有期徒刑3年");
        p1.setRemark("主犯，组织者，境外联系货源");
        case2.getPersons().add(p1);

        Person p2 = new Person();
        p2.setCaseInfo(case2);
        p2.setName("岩某");
        p2.setIdNumber("532801199202022345");
        p2.setGender("男");
        p2.setBirthDate(LocalDate.of(1992, 2, 2));
        p2.setAddress("云南省西双版纳州勐腊县");
        p2.setPhone("13900139002");
        p2.setRemark("当地收购点负责人");
        case2.getPersons().add(p2);

        Person p3 = new Person();
        p3.setCaseInfo(case2);
        p3.setName("周某");
        p3.setIdNumber("310101199003033456");
        p3.setGender("男");
        p3.setBirthDate(LocalDate.of(1990, 3, 3));
        p3.setAddress("上海市浦东新区");
        p3.setPhone("13900139003");
        p3.setRemark("网络中介，联系国内买家");
        case2.getPersons().add(p3);

        Person p4 = new Person();
        p4.setCaseInfo(case2);
        p4.setName("马某");
        p4.setIdNumber("532801199504044567");
        p4.setGender("男");
        p4.setBirthDate(LocalDate.of(1995, 4, 4));
        p4.setAddress("云南省西双版纳州勐海县");
        p4.setPhone("13900139004");
        p4.setRemark("快递代收点老板，协助运输");
        case2.getPersons().add(p4);

        ChainNode n1 = new ChainNode();
        n1.setCaseInfo(case2);
        n1.setPerson(p1);
        n1.setRole(NodeRole.ACQUISITION);
        n1.setActionTime(LocalDateTime.of(2023, 6, 15, 10, 0));
        n1.setActionLocation("中缅边境某口岸附近");
        n1.setActionDescription("黄某从缅甸非法收购野生缅甸蟒36条，每条收购价约3000元，通过边境小道偷运入境。");
        case2.getChainNodes().add(n1);

        ChainNode n2 = new ChainNode();
        n2.setCaseInfo(case2);
        n2.setPerson(p2);
        n2.setRole(NodeRole.ACQUISITION);
        n2.setActionTime(LocalDateTime.of(2023, 6, 16, 8, 0));
        n2.setActionLocation("云南省勐腊县岩某家中");
        n2.setActionDescription("岩某在当地设立收购点，负责接收黄某偷运入境的缅甸蟒，进行短期饲养和中转。");
        n2.getUpstreamNodes().add(n1);
        case2.getChainNodes().add(n2);

        ChainNode n3 = new ChainNode();
        n3.setCaseInfo(case2);
        n3.setPerson(p3);
        n3.setRole(NodeRole.ONLINE_SALES);
        n3.setActionTime(LocalDateTime.of(2023, 7, 1, 14, 0));
        n3.setActionLocation("上海市周某住处");
        n3.setOnlinePlatform("微信");
        n3.setOnlineStoreName("爬宠爱好者交流群");
        n3.setActionDescription("周某通过微信朋友圈、'爬宠爱好者'微信群发布销售信息，以每条8000-15000元的价格寻找国内买家。");
        n3.setTransactionDetails("微信聊天记录显示，周某与全国20多名买家有联系，已成交18条缅甸蟒，销售金额约18万元。");
        n3.getUpstreamNodes().add(n2);
        case2.getChainNodes().add(n3);

        ChainNode n4 = new ChainNode();
        n4.setCaseInfo(case2);
        n4.setPerson(p4);
        n4.setRole(NodeRole.TRANSPORTATION);
        n4.setActionTime(LocalDateTime.of(2023, 7, 5, 9, 0));
        n4.setActionLocation("云南省勐海县某快递代收点");
        n4.setActionDescription("马某经营的快递代收点，明知是活体野生动物，仍将缅甸蟒伪装成'宠物用品'、'绿植'等，通过多家快递公司发往全国各地。");
        n4.getUpstreamNodes().add(n2);
        case2.getChainNodes().add(n4);

        SentencingSuggestion ss1 = new SentencingSuggestion();
        ss1.setChainNode(n1);
        ss1.setCharges("非法收购、运输、出售珍贵、濒危野生动物罪");
        ss1.setLegalBasis("《中华人民共和国刑法》第三百四十一条第一款、最高人民法院、最高人民检察院《关于办理破坏野生动物资源刑事案件适用法律若干问题的解释》");
        ss1.setAggravatingFactors(Arrays.asList("累犯", "犯罪集团首要分子", "涉案动物系国家二级保护动物，数量较大", "非法获利数额巨大", "涉及跨境犯罪"));
        ss1.setMitigatingFactors(Arrays.asList("如实供述部分罪行"));
        ss1.setSuggestedPrisonTermMonths(84);
        ss1.setSuggestedFine(new BigDecimal("100000"));
        ss1.setSentencingRecommendation("建议判处有期徒刑七年，并处罚金人民币十万元，依法追缴违法所得");
        n1.setSentencingSuggestion(ss1);

        SentencingSuggestion ss2 = new SentencingSuggestion();
        ss2.setChainNode(n2);
        ss2.setCharges("非法收购、出售珍贵、濒危野生动物罪");
        ss2.setLegalBasis("《中华人民共和国刑法》第三百四十一条第一款");
        ss2.setAggravatingFactors(Arrays.asList("专门设立收购中转窝点", "涉案数量较大"));
        ss2.setMitigatingFactors(Arrays.asList("如实供述罪行", "自愿认罪认罚", "协助抓捕同案犯"));
        ss2.setSuggestedPrisonTermMonths(36);
        ss2.setSuggestedFine(new BigDecimal("30000"));
        ss2.setSentencingRecommendation("建议判处有期徒刑三年，并处罚金人民币三万元");
        n2.setSentencingSuggestion(ss2);

        SentencingSuggestion ss3 = new SentencingSuggestion();
        ss3.setChainNode(n3);
        ss3.setCharges("非法出售珍贵、濒危野生动物罪、非法利用信息网络罪");
        ss3.setLegalBasis("《中华人民共和国刑法》第三百四十一条第一款、第二百八十七条之一");
        ss3.setAggravatingFactors(Arrays.asList("利用网络非法销售野生动物，社会危害性大", "销售范围广"));
        ss3.setMitigatingFactors(Arrays.asList("如实供述罪行", "自愿认罪认罚", "积极退赃"));
        ss3.setSuggestedPrisonTermMonths(42);
        ss3.setSuggestedFine(new BigDecimal("50000"));
        ss3.setSentencingRecommendation("建议数罪并罚，判处有期徒刑三年六个月，并处罚金人民币五万元");
        n3.setSentencingSuggestion(ss3);

        SentencingSuggestion ss4 = new SentencingSuggestion();
        ss4.setChainNode(n4);
        ss4.setCharges("非法运输珍贵、濒危野生动物罪");
        ss4.setLegalBasis("《中华人民共和国刑法》第三百四十一条第一款");
        ss4.setAggravatingFactors(Arrays.asList("利用快递渠道运输，隐蔽性强", "长期从事非法运输活动"));
        ss4.setMitigatingFactors(Arrays.asList("如实供述罪行", "自愿认罪认罚", "系从犯"));
        ss4.setSuggestedPrisonTermMonths(24);
        ss4.setSuggestedFine(new BigDecimal("20000"));
        ss4.setSentencingRecommendation("建议判处有期徒刑二年，并处罚金人民币二万元");
        n4.setSentencingSuggestion(ss4);

        EcologicalCompensation ec2 = new EcologicalCompensation();
        ec2.setCaseInfo(case2);
        ec2.setDamageDescription("非法猎捕、交易国家二级保护动物缅甸蟒36条，严重破坏热带雨林生态系统食物链平衡。缅甸蟒作为顶级捕食者，对控制啮齿类动物种群、维持生态系统稳定具有关键作用。");
        ec2.setAssessedDamageAmount(new BigDecimal("540000"));
        ec2.setAssessmentBasis("《生态环境损害鉴定评估技术指南 动物损害部分》，按基准价值的3倍计算生态服务功能损失");
        ec2.setRestorationPlan("1. 支持缅甸蟒人工繁育种群建设；2. 在西双版纳自然保护区实施缅甸蟒栖息地恢复工程；3. 开展边境地区野生动物保护专项执法培训；4. 建立跨境野生动物保护合作机制。");
        ec2.setRestorationMethod("栖息地恢复+人工繁育+执法能力建设");
        ec2.setRestorationDeadline(LocalDate.of(2028, 6, 30));
        ec2.setRequiredCompensationAmount(new BigDecimal("540000"));
        ec2.setPaidCompensationAmount(BigDecimal.ZERO);
        ec2.setStatus(CompensationStatus.PENDING);
        ec2.setSupervisionUnit("云南省生态环境厅、西双版纳州国家级自然保护区管理局");
        ec2.setRestorationProgress("生态修复方案正在制定中");
        case2.setEcologicalCompensation(ec2);

        ConfiscatedItem c2i1 = new ConfiscatedItem();
        c2i1.setCaseInfo(case2);
        c2i1.setItemName("非法交易赃款");
        c2i1.setCategory(ConfiscatedItemCategory.STOLEN_MONEY);
        c2i1.setAssessedValue(new BigDecimal("180000"));
        c2i1.setQuantity(1);
        c2i1.setQuantityUnit("元");
        c2i1.setSeizureDate(LocalDate.of(2023, 12, 21));
        c2i1.setDisposalMethod(ConfiscatedDisposalMethod.HAND_OVER_TO_STATE);
        c2i1.setDisposalStatus(ConfiscatedDisposalStatus.COMPLETED);
        c2i1.setDisposalDate(LocalDate.of(2024, 1, 15));
        c2i1.setHandler("王警官");
        c2i1.setDisposalRemark("已上缴国库，含冻结的银行账户资金");
        case2.getConfiscatedItems().add(c2i1);

        ConfiscatedItem c2i2 = new ConfiscatedItem();
        c2i2.setCaseInfo(case2);
        c2i2.setItemName("缅甸蟒皮制品");
        c2i2.setCategory(ConfiscatedItemCategory.WILDLIFE_PRODUCT);
        c2i2.setAssessedValue(new BigDecimal("45000"));
        c2i2.setQuantity(4);
        c2i2.setQuantityUnit("张");
        c2i2.setSeizureDate(LocalDate.of(2023, 12, 22));
        c2i2.setDisposalMethod(ConfiscatedDisposalMethod.TRANSFER_TO_DEPARTMENT);
        c2i2.setDisposalStatus(ConfiscatedDisposalStatus.COMPLETED);
        c2i2.setDisposalDate(LocalDate.of(2024, 2, 20));
        c2i2.setHandler("李警官");
        c2i2.setDisposalRemark("已移交云南省野生动物保护站，用于科普教育展示");
        case2.getConfiscatedItems().add(c2i2);

        ConfiscatedItem c2i3 = new ConfiscatedItem();
        c2i3.setCaseInfo(case2);
        c2i3.setItemName("饲养箱及温控设备");
        c2i3.setCategory(ConfiscatedItemCategory.CRIME_TOOL);
        c2i3.setAssessedValue(new BigDecimal("12000"));
        c2i3.setQuantity(20);
        c2i3.setQuantityUnit("套");
        c2i3.setSeizureDate(LocalDate.of(2023, 12, 21));
        c2i3.setDisposalStatus(ConfiscatedDisposalStatus.PENDING);
        case2.getConfiscatedItems().add(c2i3);

        ConfiscatedItem c2i4 = new ConfiscatedItem();
        c2i4.setCaseInfo(case2);
        c2i4.setItemName("快递打包设备");
        c2i4.setCategory(ConfiscatedItemCategory.CRIME_TOOL);
        c2i4.setAssessedValue(new BigDecimal("8000"));
        c2i4.setQuantity(3);
        c2i4.setQuantityUnit("台");
        c2i4.setSeizureDate(LocalDate.of(2023, 12, 22));
        c2i4.setDisposalMethod(ConfiscatedDisposalMethod.TRANSFER_AUCTION);
        c2i4.setDisposalStatus(ConfiscatedDisposalStatus.PROCESSING);
        c2i4.setHandler("王警官");
        c2i4.setDisposalRemark("评估中，准备移送拍卖");
        case2.getConfiscatedItems().add(c2i4);

        caseInfoRepository.save(case2);
    }

    @Transactional
    public void initCase3_MultipleSpecies() {
        CaseInfo case3 = new CaseInfo();
        case3.setCaseNumber("GD-2024-128");
        case3.setCaseName("林某等人非法猎捕、销售多种野生动物案");
        case3.setCaseDescription("2023年10月至2024年2月，林某团伙在广东省北部山区，非法猎捕多种野生动物，包括虎纹蛙、穿山甲、小灵猫等，并通过自建网站和暗网进行销售。");
        case3.setFilingDate(LocalDate.of(2024, 2, 28));
        case3.setStatus(CaseStatus.UNDER_INVESTIGATION);
        case3.setHandlingUnit("广东省公安厅森林警察总队");
        case3.setCaseHandler("赵警官、孙警官");
        case3 = caseInfoRepository.save(case3);

        CaseSpecies frog = new CaseSpecies();
        frog.setCaseInfo(case3);
        frog.setSpeciesName("虎纹蛙");
        frog.setScientificName("Hoplobatrachus chinensis");
        frog.setProtectionLevel(ProtectionLevel.NATIONAL_LEVEL_2);
        frog.setTotalQuantity(156);
        frog.setAssessedValue(new BigDecimal("78000"));
        frog.setValueBasis("基准价值每只100元，国家二级保护动物按5倍计算");
        case3.getSpeciesList().add(frog);

        CaseSpecies pangolin = new CaseSpecies();
        pangolin.setCaseInfo(case3);
        pangolin.setSpeciesName("穿山甲");
        pangolin.setScientificName("Manis pentadactyla");
        pangolin.setProtectionLevel(ProtectionLevel.NATIONAL_LEVEL_1);
        pangolin.setTotalQuantity(8);
        pangolin.setAssessedValue(new BigDecimal("800000"));
        pangolin.setValueBasis("基准价值每只20000元，国家一级保护动物按10倍计算");
        pangolin.setRemark("国家一级保护动物，极度濒危物种");
        case3.getSpeciesList().add(pangolin);

        CaseSpecies civet = new CaseSpecies();
        civet.setCaseInfo(case3);
        civet.setSpeciesName("小灵猫");
        civet.setScientificName("Viverricula indica");
        civet.setProtectionLevel(ProtectionLevel.NATIONAL_LEVEL_2);
        civet.setTotalQuantity(12);
        civet.setAssessedValue(new BigDecimal("60000"));
        civet.setValueBasis("基准价值每只1000元，国家二级保护动物按5倍计算");
        case3.getSpeciesList().add(civet);

        List<CaseSpecies> speciesList = Arrays.asList(frog, pangolin, civet);
        for (CaseSpecies sp : speciesList) {
            SpeciesDisposal s1 = new SpeciesDisposal();
            s1.setCaseSpecies(sp);
            s1.setDisposalType(DisposalType.SEIZED);
            s1.setQuantity((int) (sp.getTotalQuantity() * 0.6));
            s1.setDisposalDate(LocalDate.of(2024, 3, 1));
            s1.setDisposalLocation("广东省野生动物救护中心");
            s1.setHandler("赵警官");
            s1.setVoucherNumber("KZ-GD-2024-0301-" + sp.getSpeciesName().substring(0, 2));
            sp.getDisposals().add(s1);

            SpeciesDisposal s2 = new SpeciesDisposal();
            s2.setCaseSpecies(sp);
            s2.setDisposalType(DisposalType.RELEASED);
            s2.setQuantity((int) (sp.getTotalQuantity() * 0.3));
            s2.setDisposalDate(LocalDate.of(2024, 3, 15));
            s2.setDisposalLocation("广东南岭国家级自然保护区");
            s2.setReleaseDate(LocalDate.of(2024, 3, 15));
            s2.setHandler("孙警官");
            s2.setVoucherNumber("FS-GD-2024-0315-" + sp.getSpeciesName().substring(0, 2));
            sp.getDisposals().add(s2);

            SpeciesDisposal s3 = new SpeciesDisposal();
            s3.setCaseSpecies(sp);
            s3.setDisposalType(DisposalType.DEAD);
            s3.setQuantity(sp.getTotalQuantity() - (int) (sp.getTotalQuantity() * 0.6) - (int) (sp.getTotalQuantity() * 0.3));
            s3.setDisposalDate(LocalDate.of(2024, 3, 5));
            s3.setDisposalLocation("广东省野生动物救护中心");
            s3.setHandler("赵警官");
            s3.setVoucherNumber("SW-GD-2024-0305-" + sp.getSpeciesName().substring(0, 2));
            s3.setDeathReason("猎捕过程中受伤过重，抢救无效死亡");
            s3.setRemark("已作无害化处理");
            sp.getDisposals().add(s3);
        }

        SpeciesDisposal transfer = new SpeciesDisposal();
        transfer.setCaseSpecies(pangolin);
        transfer.setDisposalType(DisposalType.TRANSFERRED_FOR_IDENTIFICATION);
        transfer.setQuantity(2);
        transfer.setDisposalDate(LocalDate.of(2024, 3, 10));
        transfer.setDisposalLocation("华南野生动物物种鉴定中心");
        transfer.setHandler("赵警官");
        transfer.setVoucherNumber("JD-GD-2024-0310-001");
        transfer.setReceivingUnit("华南野生动物物种鉴定中心");
        transfer.setRemark("用于物种鉴定和DNA溯源");
        pangolin.getDisposals().add(transfer);

        Person p1 = new Person();
        p1.setCaseInfo(case3);
        p1.setName("林某");
        p1.setIdNumber("440101198001011234");
        p1.setGender("男");
        p1.setBirthDate(LocalDate.of(1980, 1, 1));
        p1.setAddress("广东省广州市天河区");
        p1.setPhone("13700137001");
        p1.setCriminalRecord("2010年因非法狩猎罪被判处有期徒刑2年，2016年因非法经营罪被判处有期徒刑1年");
        p1.setRemark("主犯，组织者，网站运营者");
        case3.getPersons().add(p1);

        Person p2 = new Person();
        p2.setCaseInfo(case3);
        p2.setName("梁某");
        p2.setIdNumber("440201198502022345");
        p2.setGender("男");
        p2.setBirthDate(LocalDate.of(1985, 2, 2));
        p2.setAddress("广东省韶关市武江区");
        p2.setPhone("13700137002");
        p2.setRemark("猎捕负责人");
        case3.getPersons().add(p2);

        Person p3 = new Person();
        p3.setCaseInfo(case3);
        p3.setName("郑某");
        p3.setIdNumber("440301199003033456");
        p3.setGender("女");
        p3.setBirthDate(LocalDate.of(1990, 3, 3));
        p3.setAddress("广东省深圳市福田区");
        p3.setPhone("13700137003");
        p3.setRemark("财务负责人，负责收款转账");
        case3.getPersons().add(p3);

        Person p4 = new Person();
        p4.setCaseInfo(case3);
        p4.setName("谢某");
        p4.setIdNumber("441801199204044567");
        p4.setGender("男");
        p4.setBirthDate(LocalDate.of(1992, 4, 4));
        p4.setAddress("广东省清远市清城区");
        p4.setPhone("13700137004");
        p4.setRemark("负责冷链运输");
        case3.getPersons().add(p4);

        ChainNode n1 = new ChainNode();
        n1.setCaseInfo(case3);
        n1.setPerson(p1);
        n1.setRole(NodeRole.HUNTING);
        n1.setActionTime(LocalDateTime.of(2023, 10, 1, 8, 0));
        n1.setActionLocation("广东省广州市林某住处");
        n1.setActionDescription("林某策划组织非法猎捕销售野生动物团伙，制定猎捕计划、分工，租赁猎捕工具，建立销售网站。");
        case3.getChainNodes().add(n1);

        ChainNode n2 = new ChainNode();
        n2.setCaseInfo(case3);
        n2.setPerson(p2);
        n2.setRole(NodeRole.HUNTING);
        n2.setActionTime(LocalDateTime.of(2023, 10, 15, 20, 0));
        n2.setActionLocation("广东省韶关市南岭山区");
        n2.setActionDescription("梁某带领猎捕队，使用兽夹、电网、捕笼等工具，在南岭山区非法猎捕穿山甲、小灵猫、虎纹蛙等野生动物。");
        n2.getUpstreamNodes().add(n1);
        case3.getChainNodes().add(n2);

        ChainNode n3 = new ChainNode();
        n3.setCaseInfo(case3);
        n3.setPerson(p4);
        n3.setRole(NodeRole.TRANSPORTATION);
        n3.setActionTime(LocalDateTime.of(2023, 10, 20, 6, 0));
        n3.setActionLocation("广东省韶关市至广州市冷链运输路线");
        n3.setActionDescription("谢某驾驶改装冷藏车，将猎捕的野生动物活体及其制品从猎捕地点运输至广州中转仓库，使用虚假货运单逃避检查。");
        n3.getUpstreamNodes().add(n2);
        case3.getChainNodes().add(n3);

        ChainNode n4 = new ChainNode();
        n4.setCaseInfo(case3);
        n4.setPerson(p3);
        n4.setRole(NodeRole.ACQUISITION);
        n4.setActionTime(LocalDateTime.of(2023, 10, 20, 14, 0));
        n4.setActionLocation("广州市中转仓库");
        n4.setActionDescription("郑某负责接收、清点、分类野生动物，向猎捕人员支付收购款，建立销售台账，管理财务。");
        n4.getUpstreamNodes().add(n3);
        case3.getChainNodes().add(n4);

        ChainNode n5 = new ChainNode();
        n5.setCaseInfo(case3);
        n5.setPerson(p1);
        n5.setRole(NodeRole.ONLINE_SALES);
        n5.setActionTime(LocalDateTime.of(2023, 11, 1, 10, 0));
        n5.setActionLocation("广州市林某住处");
        n5.setOnlinePlatform("自建网站+暗网");
        n5.setOnlineStoreName("野味生鲜直供网");
        n5.setActionDescription("林某通过自建网站'野味生鲜直供网'和暗网渠道销售野生动物，使用加密通讯工具联系买家，虚拟货币结算。");
        n5.setTransactionDetails("已查实销售订单127笔，销售金额累计380余万元，客户涉及全国15个省市及境外地区。");
        n5.getUpstreamNodes().add(n4);
        case3.getChainNodes().add(n5);

        SentencingSuggestion ss1 = new SentencingSuggestion();
        ss1.setChainNode(n1);
        ss1.setCharges("非法猎捕、收购、运输、出售珍贵、濒危野生动物罪；非法利用信息网络罪");
        ss1.setLegalBasis("《中华人民共和国刑法》第三百四十一条第一款、第二百八十七条之一、第六十五条、第六十九条");
        ss1.setAggravatingFactors(Arrays.asList("累犯", "犯罪集团首要分子", "涉及国家一级保护动物穿山甲", "作案时间长，数量特别巨大", "利用网络和虚拟货币，手段隐蔽", "非法获利特别巨大"));
        ss1.setMitigatingFactors(List.of());
        ss1.setSuggestedPrisonTermMonths(120);
        ss1.setSuggestedFine(new BigDecimal("200000"));
        ss1.setSentencingRecommendation("建议数罪并罚，判处有期徒刑十年以上，并处罚金人民币二十万元，依法没收全部违法所得");
        n1.setSentencingSuggestion(ss1);

        EcologicalCompensation ec3 = new EcologicalCompensation();
        ec3.setCaseInfo(case3);
        ec3.setDamageDescription("非法猎捕国家一级保护动物穿山甲8只、国家二级保护动物虎纹蛙156只、小灵猫12只，严重破坏南岭生态系统生物多样性，导致极危物种种群进一步减少，生态服务功能严重受损。");
        ec3.setAssessedDamageAmount(new BigDecimal("2862000"));
        ec3.setAssessmentBasis("《生态环境损害鉴定评估技术指南》，按基准价值的3-5倍计算生态服务功能损失");
        ec3.setRestorationPlan("1. 实施穿山甲栖息地恢复与重建工程1000亩；2. 开展南岭山区野生动物本底调查；3. 建设野生动物监测站5个；4. 开展生态保护宣传教育进校园进社区活动。");
        ec3.setRestorationMethod("栖息地恢复+种群监测+宣传教育");
        ec3.setRestorationDeadline(LocalDate.of(2029, 12, 31));
        ec3.setRequiredCompensationAmount(new BigDecimal("2862000"));
        ec3.setPaidCompensationAmount(BigDecimal.ZERO);
        ec3.setStatus(CompensationStatus.UNDETERMINED);
        ec3.setSupervisionUnit("广东省生态环境厅、广东省林业局、南岭国家级自然保护区管理局");
        ec3.setRestorationProgress("案件侦查中，生态损害鉴定评估正在进行");
        case3.setEcologicalCompensation(ec3);

        ConfiscatedItem c3i1 = new ConfiscatedItem();
        c3i1.setCaseInfo(case3);
        c3i1.setItemName("非法销售赃款（虚拟货币等值");
        c3i1.setCategory(ConfiscatedItemCategory.STOLEN_MONEY);
        c3i1.setAssessedValue(new BigDecimal("3800000"));
        c3i1.setQuantity(1);
        c3i1.setQuantityUnit("元");
        c3i1.setSeizureDate(LocalDate.of(2024, 2, 29));
        c3i1.setDisposalMethod(ConfiscatedDisposalMethod.HAND_OVER_TO_STATE);
        c3i1.setDisposalStatus(ConfiscatedDisposalStatus.PROCESSING);
        c3i1.setHandler("赵警官");
        c3i1.setDisposalRemark("虚拟货币正在变现中，已冻结的银行账户资金已上缴，虚拟货币待处置");
        case3.getConfiscatedItems().add(c3i1);

        ConfiscatedItem c3i2 = new ConfiscatedItem();
        c3i2.setCaseInfo(case3);
        c3i2.setItemName("穿山甲鳞片");
        c3i2.setCategory(ConfiscatedItemCategory.WILDLIFE_PRODUCT);
        c3i2.setAssessedValue(new BigDecimal("320000"));
        c3i2.setQuantity(1200);
        c3i2.setQuantityUnit("克");
        c3i2.setSeizureDate(LocalDate.of(2024, 3, 1));
        c3i2.setDisposalMethod(ConfiscatedDisposalMethod.TRANSFER_TO_DEPARTMENT);
        c3i2.setDisposalStatus(ConfiscatedDisposalStatus.PENDING);
        c3i2.setDisposalRemark("待移交药用价值评估后移交相关部门");
        case3.getConfiscatedItems().add(c3i2);

        ConfiscatedItem c3i3 = new ConfiscatedItem();
        c3i3.setCaseInfo(case3);
        c3i3.setItemName("兽夹、捕笼等猎捕工具");
        c3i3.setCategory(ConfiscatedItemCategory.CRIME_TOOL);
        c3i3.setAssessedValue(new BigDecimal("15000"));
        c3i3.setQuantity(50);
        c3i3.setQuantityUnit("件");
        c3i3.setSeizureDate(LocalDate.of(2024, 2, 29));
        c3i3.setDisposalStatus(ConfiscatedDisposalStatus.PENDING);
        case3.getConfiscatedItems().add(c3i3);

        ConfiscatedItem c3i4 = new ConfiscatedItem();
        c3i4.setCaseInfo(case3);
        c3i4.setItemName("改装冷藏运输车");
        c3i4.setCategory(ConfiscatedItemCategory.CRIME_TOOL);
        c3i4.setAssessedValue(new BigDecimal("120000"));
        c3i4.setQuantity(1);
        c3i4.setQuantityUnit("辆");
        c3i4.setSeizureDate(LocalDate.of(2024, 2, 29));
        c3i4.setDisposalMethod(ConfiscatedDisposalMethod.TRANSFER_AUCTION);
        c3i4.setDisposalStatus(ConfiscatedDisposalStatus.PENDING);
        case3.getConfiscatedItems().add(c3i4);

        ConfiscatedItem c3i5 = new ConfiscatedItem();
        c3i5.setCaseInfo(case3);
        c3i5.setItemName("服务器及网络设备");
        c3i5.setCategory(ConfiscatedItemCategory.CRIME_TOOL);
        c3i5.setAssessedValue(new BigDecimal("35000"));
        c3i5.setQuantity(8);
        c3i5.setQuantityUnit("台");
        c3i5.setSeizureDate(LocalDate.of(2024, 2, 29));
        c3i5.setDisposalMethod(ConfiscatedDisposalMethod.LEGAL_DESTRUCTION);
        c3i5.setDisposalStatus(ConfiscatedDisposalStatus.PROCESSING);
        c3i5.setHandler("孙警官");
        c3i5.setDisposalRemark("含有犯罪证据固定后销毁，含犯罪数据销毁");
        case3.getConfiscatedItems().add(c3i5);

        ConfiscatedItem c3i6 = new ConfiscatedItem();
        c3i6.setCaseInfo(case3);
        c3i6.setItemName("小灵猫毛皮");
        c3i6.setCategory(ConfiscatedItemCategory.WILDLIFE_PRODUCT);
        c3i6.setAssessedValue(new BigDecimal("24000"));
        c3i6.setQuantity(12);
        c3i6.setQuantityUnit("张");
        c3i6.setSeizureDate(LocalDate.of(2024, 3, 1));
        c3i6.setDisposalMethod(ConfiscatedDisposalMethod.LEGAL_DESTRUCTION);
        c3i6.setDisposalStatus(ConfiscatedDisposalStatus.COMPLETED);
        c3i6.setDisposalDate(LocalDate.of(2024, 3, 10));
        c3i6.setHandler("赵警官");
        c3i6.setDisposalRemark("已无害化处理完毕，销毁");
        case3.getConfiscatedItems().add(c3i6);

        caseInfoRepository.save(case3);
    }

    @Transactional
    public void initCase4_UnbalancedDemo() {
        CaseInfo case4 = new CaseInfo();
        case4.setCaseNumber("SC-2024-099");
        case4.setCaseName("刘某等人非法猎捕红腹锦鸡案（平账异常演示）");
        case4.setCaseDescription("2024年4月，刘某等人在四川省某山区非法猎捕国家二级保护动物红腹锦鸡，案件正在侦查中，部分涉案动物尚未完成处置登记。");
        case4.setFilingDate(LocalDate.of(2024, 4, 20));
        case4.setStatus(CaseStatus.UNDER_INVESTIGATION);
        case4.setHandlingUnit("四川省绵阳市森林公安局");
        case4.setCaseHandler("周警官、吴警官");
        case4 = caseInfoRepository.save(case4);

        CaseSpecies pheasant = new CaseSpecies();
        pheasant.setCaseInfo(case4);
        pheasant.setSpeciesName("红腹锦鸡");
        pheasant.setScientificName("Chrysolophus pictus");
        pheasant.setProtectionLevel(ProtectionLevel.NATIONAL_LEVEL_2);
        pheasant.setTotalQuantity(15);
        pheasant.setAssessedValue(new BigDecimal("75000"));
        pheasant.setValueBasis("基准价值每只1000元，国家二级保护动物按5倍计算");
        pheasant.setRemark("国家二级保护动物，中国特有鸟种");
        case4.getSpeciesList().add(pheasant);

        SpeciesDisposal pd1 = new SpeciesDisposal();
        pd1.setCaseSpecies(pheasant);
        pd1.setDisposalType(DisposalType.SEIZED);
        pd1.setQuantity(8);
        pd1.setDisposalDate(LocalDate.of(2024, 4, 21));
        pd1.setDisposalLocation("四川省野生动物救护中心");
        pd1.setHandler("周警官");
        pd1.setVoucherNumber("KZ-SC-2024-0421-001");
        pheasant.getDisposals().add(pd1);

        SpeciesDisposal pd2 = new SpeciesDisposal();
        pd2.setCaseSpecies(pheasant);
        pd2.setDisposalType(DisposalType.DEAD);
        pd2.setQuantity(3);
        pd2.setDisposalDate(LocalDate.of(2024, 4, 22));
        pd2.setDisposalLocation("四川省野生动物救护中心");
        pd2.setHandler("周警官");
        pd2.setVoucherNumber("SW-SC-2024-0422-001");
        pd2.setDeathReason("猎捕时使用兽夹造成重伤，抢救无效死亡");
        pd2.setRemark("已作无害化处理");
        pheasant.getDisposals().add(pd2);

        SpeciesDisposal pd3 = new SpeciesDisposal();
        pd3.setCaseSpecies(pheasant);
        pd3.setDisposalType(DisposalType.TRANSFERRED_FOR_IDENTIFICATION);
        pd3.setQuantity(1);
        pd3.setDisposalDate(LocalDate.of(2024, 4, 25));
        pd3.setDisposalLocation("四川大学生命科学学院");
        pd3.setHandler("吴警官");
        pd3.setVoucherNumber("JD-SC-2024-0425-001");
        pd3.setReceivingUnit("四川大学生命科学学院动物鉴定实验室");
        pd3.setRemark("用于物种个体识别和亲缘关系鉴定");
        pheasant.getDisposals().add(pd3);

        CaseSpecies deer = new CaseSpecies();
        deer.setCaseInfo(case4);
        deer.setSpeciesName("小麂");
        deer.setScientificName("Muntiacus reevesi");
        deer.setProtectionLevel(ProtectionLevel.PROTECTED_TERRITORY);
        deer.setTotalQuantity(6);
        deer.setAssessedValue(new BigDecimal("18000"));
        deer.setValueBasis("基准价值每只600元，三有保护动物");
        case4.getSpeciesList().add(deer);

        SpeciesDisposal dd1 = new SpeciesDisposal();
        dd1.setCaseSpecies(deer);
        dd1.setDisposalType(DisposalType.SEIZED);
        dd1.setQuantity(4);
        dd1.setDisposalDate(LocalDate.of(2024, 4, 21));
        dd1.setDisposalLocation("四川省野生动物救护中心");
        dd1.setHandler("周警官");
        dd1.setVoucherNumber("KZ-SC-2024-0421-002");
        deer.getDisposals().add(dd1);

        SpeciesDisposal dd2 = new SpeciesDisposal();
        dd2.setCaseSpecies(deer);
        dd2.setDisposalType(DisposalType.RELEASED);
        dd2.setQuantity(2);
        dd2.setDisposalDate(LocalDate.of(2024, 5, 5));
        dd2.setDisposalLocation("四川卧龙国家级自然保护区");
        dd2.setReleaseDate(LocalDate.of(2024, 5, 5));
        dd2.setHandler("吴警官");
        dd2.setVoucherNumber("FS-SC-2024-0505-001");
        dd2.setRemark("经救护中心检查健康后放归自然");
        deer.getDisposals().add(dd2);

        Person p1 = new Person();
        p1.setCaseInfo(case4);
        p1.setName("刘某");
        p1.setIdNumber("510101199001011234");
        p1.setGender("男");
        p1.setBirthDate(LocalDate.of(1990, 1, 1));
        p1.setAddress("四川省绵阳市涪城区");
        p1.setPhone("13600136001");
        p1.setRemark("主犯，组织猎捕");
        case4.getPersons().add(p1);

        Person p2 = new Person();
        p2.setCaseInfo(case4);
        p2.setName("陈某");
        p2.setIdNumber("510101199202022345");
        p2.setGender("男");
        p2.setBirthDate(LocalDate.of(1992, 2, 2));
        p2.setAddress("四川省绵阳市安州区");
        p2.setPhone("13600136002");
        p2.setRemark("参与猎捕");
        case4.getPersons().add(p2);

        ChainNode n1 = new ChainNode();
        n1.setCaseInfo(case4);
        n1.setPerson(p1);
        n1.setRole(NodeRole.HUNTING);
        n1.setActionTime(LocalDateTime.of(2024, 4, 15, 20, 0));
        n1.setActionLocation("四川省绵阳市北川县某山区");
        n1.setActionDescription("刘某组织陈某等人，使用兽夹、鸟网等工具，在北川县山区非法猎捕红腹锦鸡、小麂等野生动物。");
        case4.getChainNodes().add(n1);

        ChainNode n2 = new ChainNode();
        n2.setCaseInfo(case4);
        n2.setPerson(p2);
        n2.setRole(NodeRole.HUNTING);
        n2.setActionTime(LocalDateTime.of(2024, 4, 15, 21, 0));
        n2.setActionLocation("四川省绵阳市北川县某山区");
        n2.setActionDescription("陈某负责布设兽夹和鸟网，先后参与3次猎捕活动。");
        n2.getUpstreamNodes().add(n1);
        case4.getChainNodes().add(n2);

        EcologicalCompensation ec4 = new EcologicalCompensation();
        ec4.setCaseInfo(case4);
        ec4.setDamageDescription("非法猎捕国家二级保护动物红腹锦鸡15只、三有保护动物小麂6只，严重破坏当地森林生态系统和生物多样性。");
        ec4.setAssessedDamageAmount(new BigDecimal("279000"));
        ec4.setAssessmentBasis("《生态环境损害鉴定评估技术指南》，按基准价值的3倍计算生态服务功能损失");
        ec4.setRestorationPlan("案件侦查终结后制定生态修复方案");
        ec4.setRestorationMethod("栖息地恢复+人工繁育放归");
        ec4.setRestorationDeadline(LocalDate.of(2028, 12, 31));
        ec4.setRequiredCompensationAmount(new BigDecimal("279000"));
        ec4.setPaidCompensationAmount(BigDecimal.ZERO);
        ec4.setStatus(CompensationStatus.UNDETERMINED);
        ec4.setSupervisionUnit("四川省生态环境厅、四川省林业和草原局");
        ec4.setRestorationProgress("案件侦查中，生态损害鉴定评估待开展");
        case4.setEcologicalCompensation(ec4);

        ConfiscatedItem c4i1 = new ConfiscatedItem();
        c4i1.setCaseInfo(case4);
        c4i1.setItemName("兽夹");
        c4i1.setCategory(ConfiscatedItemCategory.CRIME_TOOL);
        c4i1.setAssessedValue(new BigDecimal("800"));
        c4i1.setQuantity(12);
        c4i1.setQuantityUnit("个");
        c4i1.setSeizureDate(LocalDate.of(2024, 4, 21));
        c4i1.setDisposalStatus(ConfiscatedDisposalStatus.PENDING);
        case4.getConfiscatedItems().add(c4i1);

        ConfiscatedItem c4i2 = new ConfiscatedItem();
        c4i2.setCaseInfo(case4);
        c4i2.setItemName("鸟网");
        c4i2.setCategory(ConfiscatedItemCategory.CRIME_TOOL);
        c4i2.setAssessedValue(new BigDecimal("1500"));
        c4i2.setQuantity(6);
        c4i2.setQuantityUnit("张");
        c4i2.setSeizureDate(LocalDate.of(2024, 4, 21));
        c4i2.setDisposalStatus(ConfiscatedDisposalStatus.PENDING);
        case4.getConfiscatedItems().add(c4i2);

        ConfiscatedItem c4i3 = new ConfiscatedItem();
        c4i3.setCaseInfo(case4);
        c4i3.setItemName("小麂肉");
        c4i3.setCategory(ConfiscatedItemCategory.WILDLIFE_PRODUCT);
        c4i3.setAssessedValue(new BigDecimal("2400"));
        c4i3.setQuantity(20);
        c4i3.setQuantityUnit("公斤");
        c4i3.setSeizureDate(LocalDate.of(2024, 4, 21));
        c4i3.setDisposalMethod(ConfiscatedDisposalMethod.LEGAL_DESTRUCTION);
        c4i3.setDisposalStatus(ConfiscatedDisposalStatus.PROCESSING);
        c4i3.setHandler("周警官");
        c4i3.setDisposalRemark("待集中销毁");
        case4.getConfiscatedItems().add(c4i3);

        caseInfoRepository.save(case4);
    }
}
