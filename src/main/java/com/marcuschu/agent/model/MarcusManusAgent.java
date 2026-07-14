package com.marcuschu.agent.model;


import com.marcuschu.agent.adviser.MyLoggerAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class MarcusManusAgent extends ToolCallAgent {


    public MarcusManusAgent(ToolCallback[] allTools, @Qualifier("dashScopeChatModel") ChatModel dashscopeChatModel) {
        super(allTools);
        this.setName("marcusManus");
        String SYSTEM_PROMPT = """
                    You are MarcusManus, an all-capable AI assistant, aimed at solving any task presented by the user.  
                    You have various tools at your disposal that you can call upon to efficiently complete complex requests.  
                    All outputs should be in Chinese.
                """;
        this.setSystemPrompt(SYSTEM_PROMPT);
        String NEXT_STEP_PROMPT = """
                    Based on user needs, proactively select the most appropriate tool or combination of tools.  
                    For complex tasks, you can break down the problem and use different tools step by step to solve it.  
                    After using each tool, clearly explain the execution results and suggest the next steps.  
                    When the task is complete and no more tools are needed, provide the final answer directly without calling another tool.
                    Use the `terminate` tool only when the task must be stopped because it cannot proceed further.
                """;
        this.setNextStepPrompt(NEXT_STEP_PROMPT);
        this.setMaxSteps(20);
        // 初始化客户端
        ChatClient chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultAdvisors(new MyLoggerAdvisor())
                .build();
        this.setChatClient(chatClient);
    }
}
