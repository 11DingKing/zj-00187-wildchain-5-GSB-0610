# 破坏生物多样性犯罪链条式办案系统

## 项目简介

本系统用于管理破坏生物多样性犯罪案件的全链条办案，针对非法猎捕、收购、运输、网络销售野生动物的完整犯罪链条进行全流程管理。

## 核心功能

### 1. 案件管理
- 案件登记：编号、名称、描述、立案日期、状态、办案单位等
- 案件状态流转：侦查中 → 审查起诉 → 审理中 → 已结案

### 2. 涉案物种管理
- 物种信息登记：名称、学名、保护级别（国家一级/二级/三有/非保护）
- 数量统计和价值认定
- 自动校验：涉案数量 = 扣押数量 + 放生数量 + 死亡数量

### 3. 犯罪链条管理
- **四类节点角色**：
  - 🔴 猎捕 (HUNTING)
  - 🟠 收购 (ACQUISITION)
  - 🟡 运输 (TRANSPORTATION)
  - 🟢 网络销售 (ONLINE_SALES)
- 上下游关系关联，还原完整犯罪链路
- 行为时间、地点、描述记录
- 网络销售平台、店铺、交易详情记录

### 4. 人员管理
- 涉案人员基本信息
- 犯罪前科记录
- 一人可关联多个节点

### 5. 量刑建议
- 按节点行为认定罪名
- 关联适用法律条款
- 从重/从轻量刑情节记录
- 生成量刑建议参考

### 6. 生态赔偿
- 生态损害描述和评估
- 修复计划和修复方式
- 赔偿金额跟踪（应缴/已缴/欠缴）
- 修复进度监督

### 7. 统计分析
- 涉案物种类型与数量统计
- 链条各环节人数分布统计
- 网络销售平台分布统计
- 生态赔偿到位情况统计

## 技术架构

- **后端框架**: Spring Boot 3.2.5
- **数据库**: H2 (开发) / MySQL 8.0 (生产)
- **ORM**: Spring Data JPA
- **API 文档**: SpringDoc OpenAPI (Swagger)
- **Java 版本**: JDK 17

## 示例案件

系统初次启动会自动初始化 3 条完整的示例案件：

### 案件一：AH-2024-001 王某等人非法猎捕、收购、销售野生鹌鹑案
- **涉案物种**: 野生鹌鹑 2356 只（三有保护动物）
- **价值认定**: 117,800 元
- **犯罪链条**: 王某(组织猎捕) → 李某(直接猎捕) → 张某(收购) → 刘某(运输) → 陈某(淘宝销售)
- **处置去向**: 扣押 1256 + 放生 800 + 死亡 300 = 2356 ✓
- **生态赔偿**: 235,600 元（已缴 100,000 元）

### 案件二：YN-2024-056 黄某等人非法收购、运输、出售缅甸蟒案
- **涉案物种**: 缅甸蟒 36 条（国家二级保护动物）
- **价值认定**: 180,000 元
- **犯罪链条**: 黄某(缅甸收购) → 岩某(中转窝点) → 周某(微信销售) → 马某(快递运输)
- **处置去向**: 扣押 12 + 放生 20 + 死亡 4 = 36 ✓
- **生态赔偿**: 540,000 元（待缴）

### 案件三：GD-2024-128 林某等人非法猎捕、销售多种野生动物案
- **涉案物种**: 虎纹蛙 156 只 + 穿山甲 8 只 + 小灵猫 12 只
- **价值认定**: 938,000 元
- **犯罪链条**: 林某(策划) → 梁某(猎捕) → 谢某(冷链运输) → 郑某(财务) → 林某(自建网站+暗网销售)
- **生态赔偿**: 2,862,000 元（评估中）

## 快速开始

### 环境要求
- JDK 17+
- Maven 3.8+

### 启动应用

```bash
# 编译项目
mvn clean package

# 运行应用
java -jar target/wildchain-case-system-1.0.0.jar
```

或使用 Maven 直接运行：

```bash
mvn spring-boot:run
```

### 访问地址

| 服务 | 地址 |
|------|------|
| 应用接口 | http://localhost:8080 |
| Swagger 文档 | http://localhost:8080/swagger-ui.html |
| H2 数据库控制台 | http://localhost:8080/h2-console |

### H2 数据库连接信息
- JDBC URL: `jdbc:h2:mem:wildchain`
- 用户名: `sa`
- 密码: (空)

## API 接口列表

### 案件管理 `/api/cases`
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/cases` | 获取所有案件列表 |
| GET | `/api/cases/{id}` | 获取案件详情 |
| GET | `/api/cases/{id}/detail` | 获取案件完整详情（含物种、人员、链条、赔偿） |
| POST | `/api/cases` | 创建新案件 |
| PUT | `/api/cases/{id}` | 更新案件信息 |
| DELETE | `/api/cases/{id}` | 删除案件 |

### 涉案物种管理 `/api/cases/{caseId}/species`
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/cases/{caseId}/species` | 获取案件所有涉案物种 |
| GET | `/api/cases/{caseId}/species/{id}` | 获取物种详情（含处置记录） |
| POST | `/api/cases/{caseId}/species` | 添加涉案物种 |

### 涉案人员管理 `/api/cases/{caseId}/persons`
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/cases/{caseId}/persons` | 获取案件所有涉案人员 |
| POST | `/api/cases/{caseId}/persons` | 添加涉案人员 |

### 犯罪链条管理 `/api/cases/{caseId}/nodes`
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/cases/{caseId}/nodes` | 获取所有链条节点（含上下游关系） |
| GET | `/api/cases/{caseId}/nodes/visualization` | 获取链条可视化数据 |
| POST | `/api/cases/{caseId}/nodes` | 添加链条节点 |
| POST | `/api/cases/{caseId}/nodes/{id}/sentencing` | 设置节点量刑建议 |

### 生态赔偿管理 `/api/cases/{caseId}/compensation`
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/cases/{caseId}/compensation` | 获取生态赔偿信息 |
| POST | `/api/cases/{caseId}/compensation` | 创建生态赔偿记录 |
| POST | `/api/cases/{caseId}/compensation/payment` | 记录赔偿付款 |

### 统计分析 `/api/statistics`
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/statistics` | 获取全部统计数据 |
| GET | `/api/statistics/species` | 物种统计 |
| GET | `/api/statistics/chain-nodes` | 链条节点统计 |
| GET | `/api/statistics/online-platforms` | 网络平台统计 |
| GET | `/api/statistics/compensation` | 生态赔偿统计 |

## 数据库设计

### 核心表结构

| 表名 | 说明 |
|------|------|
| `case_info` | 案件基本信息 |
| `case_species` | 涉案物种信息 |
| `species_disposal` | 物种处置记录（扣押/放生/死亡） |
| `person` | 涉案人员信息 |
| `chain_node` | 犯罪链条节点 |
| `node_relation` | 节点上下游关系（关联表） |
| `sentencing_suggestion` | 量刑建议 |
| `sentencing_factor` | 从重量刑情节 |
| `mitigating_factor` | 从轻量刑情节 |
| `ecological_compensation` | 生态赔偿记录 |

## 使用 MySQL 数据库

修改 `application.yml` 或启动时指定 profile：

```bash
java -jar target/wildchain-case-system-1.0.0.jar --spring.profiles.active=mysql
```

MySQL 连接配置（application.yml）：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/wildchain?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

## 项目结构

```
src/main/java/com/wildchain/
├── WildchainCaseSystemApplication.java    # 启动类
├── config/                                  # 配置类
│   ├── OpenApiConfig.java                 # Swagger 配置
│   ├── SampleDataInitializer.java         # 示例数据初始化
│   └── WebConfig.java                      # Web 配置（CORS等）
├── controller/                              # REST API 控制层
│   ├── CaseInfoController.java
│   ├── CaseSpeciesController.java
│   ├── PersonController.java
│   ├── ChainNodeController.java
│   ├── EcologicalCompensationController.java
│   └── StatisticsController.java
├── dto/                                     # 数据传输对象
├── entity/                                  # JPA 实体类
├── enums/                                   # 枚举类型
├── exception/                               # 全局异常处理
├── repository/                              # 数据访问层
├── service/                                 # 业务逻辑层
└── util/                                    # 工具类
    └── DTOConverter.java                  # DTO 与 Entity 转换
```
