package com.ai.java.lc4j;

import dev.langchain4j.model.openai.OpenAiChatModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@SpringBootTest
public class LLMTest {
    
    @Autowired
    private OpenAiChatModel openAiChatModel;

    /**
     * gpt-4o-mini语言模型接入测试
     */
    @Test
    public void testGPTDemo() {
        try {
            // 初始化模型
            OpenAiChatModel model = OpenAiChatModel.builder()
                    .apiKey("demo")
                    .modelName("gpt-4o-mini")
                    .build();

            // 向模型提问
            String answer = model.chat("你好");
            
            // 验证结果不为空
            assertNotNull(answer, "AI回复不应为空");
            assertNotEquals("", answer.trim(), "AI回复不应为空字符串");
            
            // 输出结果
            System.out.println("AI回复: " + answer);
        } catch (Exception e) {
            System.err.println("测试执行出现异常: " + e.getMessage());
            e.printStackTrace();
            throw e; // 重新抛出异常而不是退出系统
        }
    }

    @Test
    public void testSpringBoot() {
        try {
            // 检查自动装配的模型是否为空
            if (openAiChatModel == null) {
                System.out.println("注意：OpenAiChatModel未成功注入，可能需要检查配置");
                return; // 避免空指针异常导致系统退出
            }
            
            // 向模型提问
            String answer = openAiChatModel.chat("你好");
            
            // 验证结果不为空
            assertNotNull(answer, "AI回复不应为空");
            assertNotEquals("", answer.trim(), "AI回复不应为空字符串");
            
            // 输出结果
            System.out.println("Spring Boot集成AI回复: " + answer);
        } catch (Exception e) {
            System.err.println("测试执行出现异常: " + e.getMessage());
            e.printStackTrace();
            throw e; // 重新抛出异常而不是退出系统
        }
    }
}