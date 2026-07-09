# 陪玩系统 · 项目开发协议

> 本文件是 Claude Code 在本项目的"操作规程"和"索引"。
> 它不是设计文档，而是 **约束你如何工作、从哪里开始、什么时候要去翻规范** 的协议。

---

## 1. 核心规范文档

本项目的架构与开发规范统一保存在根目录：

- `架构开发规范.md`

**触发规则：**

- 每次 **新增功能**、**修改模块边界**、**跨模块改动**、**涉及数据库 / 控制器 / Service 拆分的任务**：必须先 **Read** `架构开发规范.md` 全文，再在其约束下设计实现。
- 每次 **连续开发超过 10 个回合** 或者本会话内已经做了一轮"大改动"（新增模块 / 拆分 Service / 重构页面 / 数据库变更）：这轮改动告一段落后，主动用 `架构开发规范.md` 做一次"自查对比"，把不符合规范的地方列出来并建议整改。

---

## 2. 项目目录结构总览

```
陪玩系统/
├── 架构开发规范.md          ← 一切改动的总约束
├── backend/
│   ├── pom.xml
│   ├── common/              ← 通用模块：ApiResponse、BusinessException、LoginUser、JWT、Security
│   ├── application/         ← 启动模块 + Flyway 迁移
│   ├── module-auth/         ← 登录、验证码、JWT Token
│   ├── module-system/       ← 用户/角色/状态/字典/配置/操作日志
│   │   ├── controller/
│   │   ├── service/         ← 已拆：UserProfile / PlayerAccount / BossAccount / AdminUserMng / CustomerServiceAccount / UserQuery / SystemPortDelegate / UserAccountService(门面)
│   │   ├── dto/             ← 入参 request
│   │   ├── vo/              ← 出参 response（不暴露 Entity）
│   │   ├── entity/          ← DB 实体（不对前端暴露）
│   │   ├── port/            ← 跨模块接口：WalletQueries/Commands、PlayerQueries/StatsCommands
│   │   └── ...
│   ├── module-player/       ← 陪玩展示/试音/照片/评价
│   ├── module-report/       ← 报单提交/审核/状态流转
│   └── module-finance/      ← 结算/钱包/提现/统计
└── frontend/
    ├── src/
    │   ├── api/             ← 统一请求封装，页面只能调这里
    │   ├── components/
    │   │   ├── admin/       ← 后台通用组件 + finance/ + player/ + boss/ 业务组件
    │   ├── composables/     ← admin/ 和 player/ 的可复用逻辑
    │   ├── views/           ← 页面只做编排，不塞大量逻辑
    │   ├── store/           ← Pinia 全局状态
    │   └── types/           ← TS 类型定义
    └── ...
```

---

## 3. 技术栈速查

| 层 | 技术 |
|---|---|
| 后端框架 | Spring Boot 3.5 |
| 认证授权 | Spring Security + JWT |
| ORM | Spring Data JPA (Hibernate) |
| 数据库 | MySQL 8.4 |
| 数据库迁移 | Flyway |
| 缓存 | Redis (Lettuce) |
| 前端 | Vue 3 + TypeScript + Vite |
| 状态 | Pinia |
| 路由 | Vue Router |
| UI | Element Plus (项目自建业务组件层) |

---

## 4. 开发约束（从规范中抽取的关键戒条）

1. **模块化单体**：部署一起，代码按 `module-*` 拆
2. **依赖方向**：`Controller → Service → Repository`，禁止反向
3. **入参**：Controller 用 DTO + `@Valid`，禁止 `Map<String, ...>` 收参
4. **返回**：Controller 返回 VO，禁止直接返回 Entity
5. **跨模块**：只通过 port 接口调用，禁止直接 import 别人的 Repository / Entity
6. **前端**：页面只走 `api/` 目录封装，禁止页面直连 `http`
7. **数据库**：所有结构变更走 Flyway 脚本，禁止手改生产 Schema
8. **单一职责**：禁止一个 Service 承载多个业务域、禁止一个页面同时做编排+实现+导出

---

## 5. 自查协议

每当本会话中出现以下信号时，**主动**进行一轮自查：

- 修改了 3 个以上 Service 或 Controller
- 新建/删除了模块
- 做了数据库结构变更
- 连续开发了 15+ 回合
- 用户说了"总结一下"/"自查一下"/"检查规范"

**自查步骤：**

1. Read `架构开发规范.md`
2. 对照 16 条禁止清单逐条过
3. 对照 7 条前端强制规则
4. 输出结论：**"符合" / "部分不符合（列出问题）" / "需要整改（列出问题）"**
5. 对不符合项给出简单整改建议

---

## 6. 落地基线

| 基线项 | 状态 |
|---|---|
| 模块化单体 | ✅ |
| Map 收参 → DTO | ✅ UserAccountController 已全部替换 |
| Entity 直出 → VO | ✅ UserProfileVO + toVO |
| 前端 api/ 封装 | ✅ 页面不直连 http |
| 后台组件统一 | ✅ AdminPageShell/FilterToolbar/StatCardGrid/StatusTag/DrawerShell/FormActions |
| 前端 composables | ✅ useCsvExport / useFinanceExport / usePlayerReportForm / useReportDictionaries / useScreenshotUpload |
| Flyway | ✅ |
| 操作日志 | ✅ 管理员/报单/提现/平台配置已接 |
| 跨模块 port 收口 | ✅ 已建，后续各模块逐步切换 |
| 分页统一 | ⚠ 待落地 |
| 数据库审计字段统一 | ⚠ 待统一 |
| 软删除策略 | ⚠ 待决定 |

---

**本协议的目标：让你（Claude Code）在本项目中始终保持"架构意识"，不把代码写成只能跑但结构失控的状态。**
