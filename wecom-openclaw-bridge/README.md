# 企业微信 OpenClaw 桥接服务

## 功能
- 接收企业微信用户消息
- 转发到 OpenClaw Gateway 处理
- 将 AI 回复发送回企业微信
- 自动维护用户会话（通过 OpenClaw 的 user 字段）

## 部署步骤

### 1. 企业微信配置
1. 登录企业微信管理后台
2. 创建自建应用，记录：
   - CorpId
   - AgentId
   - Secret
3. 配置接收消息服务器：
   - URL: `https://你的域名/wecom/callback`
   - Token: 随机生成
   - EncodingAESKey: 随机生成

### 2. OpenClaw Gateway 配置
确保 OpenClaw Gateway 已启用 Chat Completions 端点：

```json5
{
  gateway: {
    http: {
      endpoints: {
        chatCompletions: { enabled: true }
      }
    }
  }
}
```

### 3. 环境变量配置
复制 `.env.example` 为 `.env`，填入配置：

```bash
WECOM_CORP_ID=你的企业ID
WECOM_AGENT_ID=应用AgentId
WECOM_SECRET=应用Secret
WECOM_TOKEN=回调Token
WECOM_AES_KEY=回调AESKey

OPENCLAW_GATEWAY_URL=http://localhost:18789
OPENCLAW_API_KEY=你的OpenClaw密钥
OPENCLAW_AGENT_ID=main
```

### 4. 启动服务
```bash
mvn spring-boot:run
```

### 5. 验证
在企业微信应用中发送消息，应该收到 OpenClaw 的回复。

## 架构
```
用户 → 企业微信 → 本服务 → OpenClaw Gateway → 本服务 → 企业微信 → 用户
```

## 技术特点
- 使用 OpenClaw 的 OpenAI 兼容 API
- 通过 `user` 字段自动维护会话上下文
- 异步处理避免企业微信 5 秒超时
- 无需额外的 Redis 或数据库

## 注意事项
- 需要公网服务器或内网穿透
- 企业微信回调要求 5 秒内响应
- 每个企业微信用户自动对应一个独立的 OpenClaw 会话
