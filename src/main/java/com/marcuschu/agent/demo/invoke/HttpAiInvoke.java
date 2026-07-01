package com.marcuschu.agent.demo.invoke;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

public class HttpAiInvoke {


    public static void main(String[] args) {

        // ================= 1. 准备配置参数 =================
        // 从环境变量获取 API Key
        String apiKey = TestApiKey.API_KEY;
        if (apiKey == null || apiKey.trim().isEmpty()) {
            System.err.println("错误：未找到环境变量 DASHSCOPE_API_KEY，请先配置。");
            return;
        }

        // 拼接完整的请求 URL
        String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";


        // ================= 2. 构建 JSON 请求体 =================
        // 使用 Hutool 的 JSONUtil 构建，比手动拼接字符串更安全、优雅

        JSONObject systemMsg = JSONUtil.createObj()
                .set("role", "system")
                .set("content", "You are a helpful assistant.");

        JSONObject userMsg = JSONUtil.createObj()
                .set("role", "user")
                .set("content", "你是谁？");

        JSONArray messages = JSONUtil.createArray();
        messages.add(systemMsg);
        messages.add(userMsg);

        JSONObject input = JSONUtil.createObj()
                .set("messages", messages);

        JSONObject parameters = JSONUtil.createObj()
                .set("result_format", "message");

        JSONObject requestBody = JSONUtil.createObj()
                .set("model", "qwen-plus")
                .set("input", input)
                .set("parameters", parameters);


        // ================= 3. 发送 HTTP POST 请求 =================

        HttpResponse response = HttpRequest.post(url)
                // 设置请求头
                .header("Authorization", "Bearer " + apiKey)
                .contentType("application/json")
                // 设置请求体
                .body(requestBody.toString())
                // ⏱️ 大模型生成文本较慢，建议将超时时间设置长一点（例如 30000 毫秒 = 30秒）
                .timeout(30000)
                .execute();


        // ================= 4. 处理响应结果 =================

        if (response.isOk()) {
            System.out.println("✅ 请求成功！响应结果：");
            // 使用 Hutool 格式化输出 JSON，方便阅读
            System.out.println(JSONUtil.formatJsonStr(response.body()));
        } else {
            System.err.println("❌ 请求失败！");
            System.err.println("HTTP 状态码: " + response.getStatus());
            System.err.println("错误响应体: " + response.body());
        }
    }


}
