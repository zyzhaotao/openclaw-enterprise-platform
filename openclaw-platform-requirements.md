# OpenClaw 企业协作平台 - 需求文档

## 1. 项目概述
基于 OpenClaw 的企业级 AI 协作平台，支持多角色权限管理、语音对话、工作记录自动归档和知识库智能检索。

## 2. 技术栈
- **后端**: Java 17 + Spring Boot 3.2
- **数据库**: MySQL 8.0
- **前端**: Vue 3 + Element Plus
- **移动端**: UniApp
- **语音转录**: 阿里云语音识别
- **向量数据库**: Qdrant
- **版本控制**: GitLab

## 3. 核心功能

### 3.1 用户系统
- 用户不能自助注册，由超级管理员创建
- 用户信息存储在 MySQL：
  - 用户名、密码（加密）
  - 角色（运维、研发、销售等）
  - OpenClaw 模式（企业共享/个人私有）
  - 个人 OpenClaw 配置（Gateway URL、API Key）
- JWT 认证

### 3.2 OpenClaw 集成（双模式）
**企业共享模式**：
- 所有用户共用一个 OpenClaw Gateway
- 通过 session 隔离不同用户的对话

**个人私有模式**：
- 用户可配置自己的 OpenClaw 实例
- Gateway URL 和 API Key 存储在数据库
- 用户可在设置中切换使用哪个助手

### 3.3 对话功能
**输入方式**：
- 文字输入
- 语音输入（阿里云语音识别自动转文字）

**对话记录**：
- 所有对话历史存储在 MySQL
- 记录：用户ID、时间戳、角色（user/assistant）、内容

**工作记录导出**：
- 触发条件：用户明确说"请记录并上传"或类似指令
- 处理流程：
  1. AI 分析对话内容
  2. 提取结构化信息（客户名、需求、报价等）
  3. 生成格式化 Markdown 报告
  4. 上传到 GitLab 对应目录

### 3.4 GitLab 集成
**配置管理**：
- GitLab 配置存储在数据库：
  - GitLab URL
  - Access Token
  - 项目 ID
  - 角色权限映射（角色 → GitLab 路径）
- 管理员可在后台配置页面管理

**文件组织结构**：
```
gitlab-project/
├── sales/
│   ├── 张三/
│   │   ├── 2026-03/
│   │   │   ├── 2026-03-11_客户拜访记录.md
│   │   │   └── 2026-03-15_报价单.md
│   │   └── 2026-04/
│   └── 李四/
├── dev/
│   └── 王五/
└── ops/
    └── 赵六/
```

**权限控制**：
- 销售角色只能访问 `sales/` 目录
- 研发角色只能访问 `dev/` 目录
- 运维角色只能访问 `ops/` 目录

### 3.5 知识库检索（RAG）
**向量化索引**：
- 定期同步 GitLab 文件到 Qdrant
- 只索引用户有权限的目录
- 支持增量更新

**智能问答**：
- 用户提问："过去三个月哪些客户提到价格问题？"
- 系统流程：
  1. 向量检索相关文档片段
  2. 权限过滤（只返回用户有权限的内容）
  3. 相关内容 + 问题 → 大模型分析
  4. 返回结构化答案

### 3.6 管理后台
**超级管理员功能**：
- 用户管理：创建、编辑、删除用户
- 角色管理：定义角色及权限
- GitLab 配置：配置项目、权限映射
- 系统配置：OpenClaw、阿里云、Qdrant 配置

**普通用户功能**：
- 个人设置：修改密码
- OpenClaw 配置：切换企业/个人模式，配置个人实例
- 对话历史查看

## 4. 数据库设计（主要表）

### users（用户表）
- id, username, password, role, openclaw_mode
- personal_gateway_url, personal_api_key
- created_at, updated_at

### chat_history（对话历史）
- id, user_id, session_id, role, content
- created_at

### gitlab_config（GitLab 配置）
- id, gitlab_url, access_token, project_id
- created_at, updated_at

### role_permissions（角色权限）
- id, role, gitlab_path
- created_at

### documents（文档索引）
- id, user_id, gitlab_path, file_name
- vector_id（Qdrant 中的 ID）
- created_at, updated_at

## 5. 开发优先级

**Phase 1 - 基础功能**：
1. 用户认证系统
2. 管理后台（用户管理）
3. OpenClaw 集成（企业共享模式）
4. 文字对话功能
5. 对话历史记录

**Phase 2 - 核心功能**：
6. 语音输入（阿里云）
7. GitLab 集成（上传报告）
8. 报告格式化生成
9. GitLab 配置管理页面

**Phase 3 - 高级功能**：
10. Qdrant 集成
11. RAG 知识库检索
12. 个人 OpenClaw 模式
13. UniApp 移动端

## 6. 部署架构
```
┌─────────────┐
│   Nginx     │ (反向代理)
└──────┬──────┘
       │
┌──────▼──────────────────────┐
│  Spring Boot Application    │
│  (Port 8080)                │
└──┬────┬────┬────┬───────┬───┘
   │    │    │    │       │
   ▼    ▼    ▼    ▼       ▼
MySQL OpenClaw GitLab Qdrant 阿里云
      Gateway   API
```

---

**文档版本**: v1.0  
**更新时间**: 2026-03-11
