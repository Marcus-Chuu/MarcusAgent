package com.marcuschu.agent.adviser;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.ai.chat.client.advisor.api.*;
import org.springframework.ai.chat.model.MessageAggregator;
import reactor.core.publisher.Flux;

@Slf4j
public class MyLoggerAdvisor implements CallAroundAdvisor, StreamAroundAdvisor {

    @Override
    public @NonNull String getName() {
        return this.getClass().getSimpleName();
    }


    @Override
    public int getOrder() {
        return 0;
    }


    @Override
    public @NonNull AdvisedResponse aroundCall(@NonNull AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        this.before(advisedRequest);
        AdvisedResponse advisedResponse = chain.nextAroundCall(advisedRequest);
        this.observeAfter(advisedResponse);
        return advisedResponse;
    }



    @Override
    public @NonNull Flux<AdvisedResponse> aroundStream(@NonNull AdvisedRequest advisedRequest, StreamAroundAdvisorChain chain) {
        this.before(advisedRequest);
        Flux<AdvisedResponse> advisedResponses = chain.nextAroundStream(advisedRequest);
        return (new MessageAggregator()).aggregateAdvisedResponse(advisedResponses, this::observeAfter);
    }



    /**
     * 打印请求内容
     * @param request AI 请求
     */
    private void before(AdvisedRequest request) {
        log.info("AI Request : {}", request.userText());
    }


    /**
     * 打印 AI 输出日志
     * @param advisedResponse 输出拦截
     */
    private void observeAfter(AdvisedResponse advisedResponse) {
        assert advisedResponse.response() != null;
        log.info("AI Response: {}", advisedResponse.response().getResult().getOutput().getText());
    }

}
