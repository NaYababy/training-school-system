package org.yu.ai.controller;

import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.TokenStream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.remoting.http12.message.ServerSentEvent;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.yu.ai.agent.GuiGuZi;
import org.yu.ai.engine.llm.QwenEngine;
import org.yu.ai.engine.llm.ZhiPuEngine;
import org.yu.ai.utils.TokenStreamToSseUtils;
import reactor.core.publisher.Flux;


@Validated
@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/aiConvSession")
public class AiConvSessionController {

    /**
     * 测试Qwen
     * @param userMessage
     * @return
     */
    @PostMapping(value = "/sse/testChatQwen", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> testChatQwen(@RequestParam(value = "userMessage") String userMessage) {
        try {
            GuiGuZi guiGuZi = AiServices.create(GuiGuZi.class, QwenEngine.getQwenPlusStreaming());
            TokenStream tokenStream = guiGuZi.chat(userMessage);
            return TokenStreamToSseUtils.convertTokenStreamToSse(tokenStream);
        } catch (Exception e) {
            log.error("AI service initialization error", e);
            return TokenStreamToSseUtils.createErrorSseFlux();
        }
    }

    /**
     * 测试Glm47
     * @param userMessage
     * @return
     */
    @PostMapping(value = "/sse/testChatGlm47", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> testChatGlm47(@RequestParam(value = "userMessage") String userMessage) {
        try {
            GuiGuZi guiGuZi = AiServices.create(GuiGuZi.class, ZhiPuEngine.getGlm47Streaming());
            TokenStream tokenStream = guiGuZi.chat(userMessage);
            return TokenStreamToSseUtils.convertTokenStreamToSse(tokenStream);
        } catch (Exception e) {
            log.error("AI service initialization error", e);
            return TokenStreamToSseUtils.createErrorSseFlux();
        }
    }

}
