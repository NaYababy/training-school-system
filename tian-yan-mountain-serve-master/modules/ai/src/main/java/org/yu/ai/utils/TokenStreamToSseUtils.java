package org.yu.ai.utils;

import dev.langchain4j.service.TokenStream;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.remoting.http12.message.ServerSentEvent;
import org.yu.common.core.constant.SseEventTypeConstants;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
public class TokenStreamToSseUtils {

    /**
     * 将 TokenStream 转换为 SSE Flux
     * @param tokenStream TokenStream 实例
     * @return SSE Flux
     */
    public static Flux<ServerSentEvent<String>> convertTokenStreamToSse(TokenStream tokenStream) {

        if (tokenStream == null) {throw new IllegalArgumentException("tokenStream 不能为空");}

        // 使用 Sinks.Many 创建一个可以手动推送数据的 Flux
        Sinks.Many<ServerSentEvent<String>> sink = Sinks.many().unicast().onBackpressureBuffer();
        // 用于取消流的标记
        AtomicBoolean isCancel = new AtomicBoolean(false);
        try {
            tokenStream
                .onPartialResponseWithContext((partialResponse, context) -> {
                    if (isCancel.get()){
                        log.info("取消正文流");
                        context.streamingHandle().cancel();
                    }else {
                        // 正文内容
                        emitSseEvent(sink, SseEventTypeConstants.CONTENT, partialResponse.text());
                    }
                })
                .onPartialThinkingWithContext((partialThinking, context) -> {
                    // 思考内容
                    if (isCancel.get()){
                        log.info("取消思考流");
                        context.streamingHandle().cancel();
                    }else {
                        emitSseEvent(sink, SseEventTypeConstants.THINK, partialThinking.text());
                    }
                })
                .onRetrieved(contents -> {
                    // 检索到的内容
                    emitSseEvent(sink, "retrieved", "检索到内容");
                })
                .onIntermediateResponse(intermediateResponse -> {
                    // 中间响应，通常包含思考和工具调用
                    emitSseEvent(sink, "intermediate_response", intermediateResponse.aiMessage().text());
                })
                .onPartialToolCall(partialToolCall -> {
                    // 部分工具调用信息
                    emitSseEvent(sink, "partial_tool_call", partialToolCall.partialArguments());
                })
                .beforeToolExecution(beforeToolExecution -> {
                    // 工具执行前的信息
                    emitSseEvent(sink, "before_tool_execution", "工具执行前");
                })
                .onToolExecuted(toolExecution -> {
                    // 工具执行后的信息
                    emitSseEvent(sink, "tool_executed", "工具执行后");
                })
                .onCompleteResponse(response -> {
                    // 发送完成事件
                    emitSseEvent(sink, SseEventTypeConstants.COMPLETE, "");
                    // 主动终止 SSE 流并标记为正常终止
                    sink.tryEmitComplete();
                })
                .onError(error -> {
                    // 发送错误事件
                    emitErrorEvent(sink, error.getMessage());
                    // 主动终止 SSE 流并标记为错误终止
                    sink.tryEmitError(error);
                })
                .start(); // 启动流

            // 返回 Flux，并添加错误处理和超时机制
            return sink.asFlux()
                .doOnError(e ->{
                    isCancel.set(true);
                    log.error("SSE stream processing error", e);
                } )
                .doOnCancel(() -> {
                    isCancel.set(true);
                    log.info("SSE stream canceled");
                })
                .doOnError(e -> {
                    log.error("SSE stream error", e);
                })
                .timeout(Duration.ofMinutes(30)) // 超时关闭，避免资源泄漏
                .doFinally(signalType -> log.info("SSE stream closed: {}", signalType));

        } catch (Exception e) {
            log.error("AI service initialization or stream setup error", e);
            return createErrorSseFlux("AI 服务初始化失败，请稍后重试：" + escapeJson(e.getMessage()));
        }
    }

    /**
     * 发送 SSE 事件
     * @param sink Sinks.Many 实例
     * @param eventType 事件类型
     * @param data 事件数据
     */
    private static void emitSseEvent(Sinks.Many<ServerSentEvent<String>> sink, String eventType, String data) {
        sink.tryEmitNext(ServerSentEvent.<String>builder()
            .id(UUID.randomUUID().toString())
            .event(eventType) // 使用 event 字段区分类型
            .data(data)
            .build());
    }

    /**
     * 发送错误事件
     * @param sink Sinks.Many 实例
     * @param e Exception 异常对象
     */
    private static void emitErrorEvent(Sinks.Many<ServerSentEvent<String>> sink, Exception e) {
        emitSseEvent(sink, SseEventTypeConstants.ERROR, e.getMessage()==null ? "Error occurred" : e.getMessage());
    }

    /**
     * 发送错误事件
     * @param sink Sinks.Many 实例
     * @param errorMessage 错误消息
     */
    private static void emitErrorEvent(Sinks.Many<ServerSentEvent<String>> sink, String errorMessage) {
        emitSseEvent(sink, SseEventTypeConstants.ERROR, errorMessage==null ? "Error occurred" : errorMessage);
    }

    /**
     * 创建错误事件
     * @param errorMessage 错误消息
     * @return 错误事件
     */
    public static Flux<ServerSentEvent<String>> createErrorSseFlux(String errorMessage) {
        return Flux.just(ServerSentEvent.<String>builder()
            .id(UUID.randomUUID().toString())
            .event(SseEventTypeConstants.ERROR)
            .data("{\"type\": \"fatal\", \"data\": \"" + (StringUtils.isNotBlank(errorMessage) ? errorMessage : "Error occurred") + "\"}")
            .build());
    }

    /**
     * 创建错误事件
     * @return 错误事件
     */
    public static Flux<ServerSentEvent<String>> createErrorSseFlux(){
        return createErrorSseFlux("Error occurred");
    }

    /**
     * 转义 JSON 字符串中的特殊字符
     * @param text 输入的文本
     * @return 转义后的 JSON 字符串
     */
    private static String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\b", "\\b")
            .replace("\f", "\\f")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }
}
