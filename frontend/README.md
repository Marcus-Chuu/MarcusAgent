# Marcus AI 前端

## 启动

```bash
npm install
npm run dev
```

默认访问 `http://localhost:5173`，后端地址为 `http://localhost:8123/api`。

如需修改后端地址，可在 `frontend/.env.local` 中配置：

```bash
VITE_API_BASE_URL=http://localhost:8123/api
```

页面通过浏览器原生 `EventSource` 接收 Spring Boot 的 SSE 流，Axios 负责统一 API 实例和 URL 参数编码。
