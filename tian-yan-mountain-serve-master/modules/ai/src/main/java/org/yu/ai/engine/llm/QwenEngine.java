package org.yu.ai.engine.llm;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * 千问大语言模型引擎
 */
@Component
public class QwenEngine {

    @Value("${langchain4j.aliyun.api-key}")
    private String apiKey;

    @Value("${langchain4j.aliyun.base-url}")
    private String baseUrl;

    @Value("${langchain4j.aliyun.modelname.qwen3.5-plus}")
    private String modelNameQwenPlus;

    /**千问3.5-plus模型实例*/
    private static OpenAiChatModel qwenPlus;

    /**千问3.5-plus流式模型实例*/
    private static OpenAiStreamingChatModel qwenPlusStreaming;


    /**初始化*/
    @PostConstruct
    public void init() {
        // 构建千问3.5-plus模型实例
        qwenPlus = OpenAiChatModel.builder()
                    .apiKey(apiKey)
                    .baseUrl(baseUrl)
                    .modelName(modelNameQwenPlus)
                    .build();

        // 构建千问3.5-plus流式模型实例
        qwenPlusStreaming = OpenAiStreamingChatModel.builder()
                    .apiKey(apiKey)
                    .baseUrl(baseUrl)
                    .modelName(modelNameQwenPlus)
                    .customParameters(
                        new HashMap<String, Object>(){{
                            put("enable_thinking",true);
                        }}
                    )
                    .timeout(Duration.ofSeconds(60))
                    .temperature(0.8)
                    .build();
    }


    /**获取千问3.5-plus模型实例*/
    public static OpenAiChatModel getQwenPlus() {
        if (qwenPlus == null) {throw new IllegalStateException("qwenPlus尚未初始化完成");}
        return qwenPlus;
    }

    /**获取千问3.5-plus流式模型实例*/
    public static OpenAiStreamingChatModel getQwenPlusStreaming() {
        if (qwenPlusStreaming == null) {throw new IllegalStateException("qwenPlusStreaming尚未初始化完成");}
        return qwenPlusStreaming;
    }
}
