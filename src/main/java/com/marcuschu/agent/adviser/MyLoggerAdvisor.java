package com.marcuschu.agent.adviser;


import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.*;
import reactor.core.publisher.Flux;

public class MyLoggerAdvisor implements CallAdvisor, StreamAdvisor {

    private static final Logger log = LoggerFactory.getLogger(MyLoggerAdvisor.class);

    @Override
    public @NonNull String getName() {
        return this.getClass().getSimpleName();
    }


    @Override
    public int getOrder() {
        return 0;
    }


    @Override
    public @NonNull ChatClientResponse adviseCall(@NonNull ChatClientRequest request, CallAdvisorChain chain) {
        this.before(request);
        ChatClientResponse response = chain.nextCall(request);
        this.observeAfter(response);
        return response;
    }



    @Override
    public @NonNull Flux<ChatClientResponse> adviseStream(@NonNull ChatClientRequest request, StreamAdvisorChain chain) {
        this.before(request);
        return chain.nextStream(request).doOnNext(this::observeAfter);
    }



    /**
     * 打印请求内容
     * @param request AI 请求
     */
    private void before(ChatClientRequest request) {
        log.info("AI Request : {}", request.prompt().getUserMessage().getText());
    }


    /**
     * 打印 AI 输出日志
     * @param response 输出拦截
     */
    private void observeAfter(ChatClientResponse response) {
        if (response.chatResponse() != null && response.chatResponse().getResult() != null) {
            log.info("AI Response: {}", response.chatResponse().getResult().getOutput().getText());
        }
    }

}
