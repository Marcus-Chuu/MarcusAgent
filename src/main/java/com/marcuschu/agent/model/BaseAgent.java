package com.marcuschu.agent.model;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Data
@Slf4j
public abstract class BaseAgent {

    // 核心属性
    private String name;

    // 提示
    private String systemPrompt;
    private String nextStepPrompt;

    // 状态
    private AgentState state = AgentState.IDLE;

    // 执行控制
    private int maxSteps = 10;
    private int currentStep = 0;

    // LLM
    private ChatClient chatClient;

    // Memory (需要自主维护上下文)
    private List<Message> messageList = new ArrayList<>();


    /**
     * 运行代理
     * @param userPrompt
     * @return 执行结果
     */
    public String run(String userPrompt) {
        if (this.state != AgentState.IDLE) {
            throw new RuntimeException("Cannot run agent from state : " + this.state);
        }
        if (StringUtils.isEmpty(userPrompt)) {
            throw new RuntimeException("Cannot run agent with empty user prompt");
        }
        // 更改状态
        state = AgentState.RUNNING;
        currentStep = 0;
        // 记录消息上下文
        messageList.add(new UserMessage(userPrompt));
        // 保存结果列表
        List<String> results = new ArrayList<>();
        try {
            for (int i = 0; i < maxSteps && state == AgentState.RUNNING; i++) {
                int stepNum = i + 1;
                currentStep = stepNum;
                log.info("Executing step {} / {}", stepNum, maxSteps);
                // 单步执行
                String stepResult = this.step();
                String result = "Step " + stepNum + ": " + stepResult;
                results.add(result);
            }
            // 检查是否超出步数限制
            if (state == AgentState.RUNNING && currentStep >= maxSteps) {
                state = AgentState.FINISHED;
                results.add("Terminated: Reached max steps (" + maxSteps + ")");
            }
            return String.join("\n", results);
        } catch (Exception e) {
            state = AgentState.ERROR;
            log.error("Error executing agent: ", e);
            return "执行错误" + e.getMessage();
        } finally {
            // 清理资源
            this.cleanup();
        }
    }


    /**
     * 执行单个步骤
     * @return 步骤执行结果
     */
    public abstract String step();


    /**
     * 清理资源
     */
    protected void cleanup() {};


    /**
     * 运行代理 (流式输出)
     * @param userPrompt 用户提示词
     * @return SseEmitter 实例
     */
    public SseEmitter runStream(String userPrompt) {

        // 创建 SseEmitter , 设置较长的超时时间
        SseEmitter emitter = new SseEmitter(5 * 60 * 1000L);
        // 使用异步线程, 避免阻塞主线程
        CompletableFuture.runAsync(() -> {
            try {
                if (this.state != AgentState.IDLE) {
                    emitter.send("错误: 无法从该状态运行代理: " + this.state);
                    emitter.complete();
                    return;
                }
                if (StringUtils.isEmpty(userPrompt)) {
                    emitter.send("错误: 不能使用空提示词运行代理: " + this.state);
                    emitter.complete();
                    return;
                }
                // 更改状态
                state = AgentState.RUNNING;
                currentStep = 0;
                // 记录消息上下文
                messageList.add(new UserMessage(userPrompt));
                try {
                    for (int i = 0; i < maxSteps && state == AgentState.RUNNING; i++) {
                        int stepNum = i + 1;
                        currentStep = stepNum;
                        log.info("Executing step {} / {}", stepNum, maxSteps);
                        // 单步执行
                        String stepResult = this.step();
                        emitter.send("Step " + stepNum + ": " + stepResult);
                    }
                    // 检查是否超出步数限制
                    if (state == AgentState.RUNNING && currentStep >= maxSteps) {
                        state = AgentState.FINISHED;
                        emitter.send("执行结束: 达到最大步骤数 (" + maxSteps + ")");
                    }
                    // 正常完成
                    emitter.complete();
                } catch (Exception e) {
                    state = AgentState.ERROR;
                    log.error("执行智能体失败: ", e);
                    try {
                        emitter.send("执行错误: " + e.getMessage());
                        emitter.complete();
                    } catch (Exception ex) {
                        emitter.completeWithError(ex);
                    }
                } finally {
                    // 清理资源
                    this.cleanup();
                }
            } catch (IOException e) {
                emitter.completeWithError(e);
                log.error("Error sending SSE event: ", e);
            }
        });
        // 设置超时和回调
        emitter.onTimeout(() -> {
            this.state = AgentState.ERROR;
            this.cleanup();
            log.error("SSE connection timed out");
        });
        emitter.onCompletion(() -> {
            if (this.state == AgentState.RUNNING) {
                this.state = AgentState.FINISHED;
            }
            this.cleanup();
            log.info("SSE connection completed");
        });
        return emitter;
    }
}

