package com.marcuschu.agent.app;


import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

@SpringBootTest
@ActiveProfiles("local")
public class LoveAppTest {


    @Resource
    private LoveApp loveApp;

    @Test
    void doChat() {
        String chatId = UUID.randomUUID().toString();
        // 第一轮对话
        String message = "你好，我是 MarcusChu";
        String response = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(response);

        // 第二轮对话
        message = "怎么让另一半(yuna)更爱我 ?";
        response = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(response);

        // 第三轮对话
        message = "我的另一半叫什么来着 ? 我刚刚和你说过的, 帮我回忆一下";
        response = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(response);
    }


    @Test
    void doChatWithReport() {
        String chatId = UUID.randomUUID().toString();
        // 第一轮对话
        String message = "你好，我是 MarcusChu, 如何让另一半更爱我";
        LoveApp.LoveReport loveReport = loveApp.doChatWithReport(message, chatId);
        Assertions.assertNotNull(loveReport);
    }





}
