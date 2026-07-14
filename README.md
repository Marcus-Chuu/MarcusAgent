# MarcusAgent

AI 应用智能体。

## 本地配置

项目默认启用 `local` profile。在 `src/main/resources/application-local.yml` 中配置本地 API Key：

```yaml
spring:
  ai:
    dashscope:
      api-key: 你的真实API Key
```

使用 IDEA 启动 `MarcusAgentApplication`，并确认运行配置中的 `Active profiles` 为 `local`。

> `application-local.yml` 包含本地敏感信息，已加入 `.gitignore`，请勿提交到 Git。
