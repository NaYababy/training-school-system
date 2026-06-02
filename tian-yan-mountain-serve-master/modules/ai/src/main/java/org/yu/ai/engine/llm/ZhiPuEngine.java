package org.yu.ai.engine.llm;

import com.alibaba.fastjson2.JSONObject;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;

/**
 * 智普大语言模型引擎
 */
@Component
public class ZhiPuEngine {

    @Value("${langchain4j.zhipu.api-key}")
    private String apiKey;

    @Value("${langchain4j.zhipu.base-url}")
    private String baseUrl;

    @Value("${langchain4j.zhipu.modelname.glm-4_7}")
    private String modelNameGlm47;

    /**glm-4.7 模型*/
    private static OpenAiStreamingChatModel glm47Streaming;

    /**初始化*/
    @PostConstruct
    public void init() {
        // 初始化glm-4.7模型
        JSONObject glm47Parameter = new JSONObject();
        glm47Parameter.put("type","enabled");
        glm47Streaming = OpenAiStreamingChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelNameGlm47)
                .timeout(Duration.ofSeconds(60))
                .returnThinking(true)
                .customParameters(
                    new HashMap<String, Object>(){{
                        put("thinking",glm47Parameter);
                    }}
                )
                .temperature(0.8)
                .build();
    }

    /**获取glm-4.7模型*/
    public static OpenAiStreamingChatModel getGlm47Streaming() {
        if (glm47Streaming == null) {throw new IllegalStateException("glm47Streaming尚未初始化完成");}
        return glm47Streaming;
    }
}
