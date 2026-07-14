package com.marcuschu.agent.adviser;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.*;
import reactor.core.publisher.Flux;

public class ReReadingAdvisor implements CallAdvisor, StreamAdvisor {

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
        return chain.nextCall(this.before(request));
    }



    @Override
    public @NonNull Flux<ChatClientResponse> adviseStream(@NonNull ChatClientRequest request, StreamAdvisorChain chain) {
        return chain.nextStream(this.before(request));
    }


    /**
     * 重新用户问题
     * @param request 拦截用户请求
     * @return AdvisedRequest
     */
    private ChatClientRequest before(ChatClientRequest request) {
        String input = request.prompt().getUserMessage().getText();
        ChatClientRequest updated = request.mutate()
                .prompt(request.prompt().augmentUserMessage(
                        input + System.lineSeparator() + "Read the question again: " + input))
                .build();
        log.info("Re2 AI Request : {}", input);
        return updated;
    }

}
