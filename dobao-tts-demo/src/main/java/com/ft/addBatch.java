package com.ft;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ft.doubaotts.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.net.URI;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class addBatch {

    // TTS WebSocket 请求地址
    private static final String ENDPOINT = "wss://openspeech.bytedance.com/api/v3/tts/bidirection";

    // JSON 序列化工具
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 根据语音类型获取对应资源ID
     */
    public static String voiceToResourceId(String voice) {
        if (voice.startsWith("S_")) {
            return "volc.megatts.default";
        }
        return "volc.service_type.10029";
    }

    public static void main(String[] args) throws Exception {
        // 🔧 配置参数
        //String appId = "8163930363";
        String appId = "1780394820";
        //String accessToken = "KJ5qvBU8yHr3gHY_rhSYBMY1FFPvdJo2";
        String accessToken = "-lrrTUuvNenLkWmijqjT3jig2bKvkzqp";
        String resourceId = "seed-tts-2.0";
        String voice = "zh_female_jitangnv_saturn_bigtts";
        String encoding = "wav";
        // ✅ 自定义输出目录（自动创建）
        String outputDir = "D:/tts_output/";
        Files.createDirectories(new File(outputDir).toPath());

        // ✅ 批量输入：文本 -> 文件名
        Map<String, String> textToFileMap = Map.ofEntries(
                Map.entry("宝宝~你看你又急！", "宝宝~你看你又急.wav")
        );


        // 校验参数
        if (appId.isEmpty() || accessToken.isEmpty()) {
            throw new IllegalArgumentException("请设置appId和accessToken系统属性");
        }

        // WebSocket 请求头
        Map<String, String> headers = Map.of(
                "X-Api-App-Key", appId,
                "X-Api-Access-Key", accessToken,
                "X-Api-Resource-Id", resourceId.isEmpty() ? voiceToResourceId(voice) : resourceId,
                "X-Api-Connect-Id", UUID.randomUUID().toString()
        );

        // 创建客户端
        SpeechWebSocketClient client = new SpeechWebSocketClient(new URI(ENDPOINT), headers);
        try {
            client.connectBlocking(); // 连接服务
            Map<String, Object> request = Map.of(
                    "user", Map.of("uid", UUID.randomUUID().toString()),
                    "namespace", "BidirectionalTTS",
                    "req_params", Map.of(
                            "speaker", voice,
                            "audio_params", Map.of(
                                    "format", encoding,
                                    "sample_rate", 24000,
                                    "enable_timestamp", true),
                            "additions", objectMapper.writeValueAsString(Map.of(
                                    "disable_markdown_filter", false)))
            );

            client.sendStartConnection();
            client.waitForMessage(MsgType.FULL_SERVER_RESPONSE, EventType.CONNECTION_STARTED);

            // ✅ 遍历 Map，批量生成语音文件
            for (Map.Entry<String, String> entry : textToFileMap.entrySet()) {
                String text = entry.getKey();
                String fileName = entry.getValue();

                System.out.println("正在生成音频：" + text + " → " + fileName);

                // 每个文本对应一个会话
                String sessionId = UUID.randomUUID().toString();
                ByteArrayOutputStream audioStream = new ByteArrayOutputStream();

                // 启动会话
                Map<String, Object> startReq = Map.of(
                        "user", request.get("user"),
                        "namespace", request.get("namespace"),
                        "req_params", request.get("req_params"),
                        "event", EventType.START_SESSION.getValue()
                );
                client.sendStartSession(objectMapper.writeValueAsBytes(startReq), sessionId);
                client.waitForMessage(MsgType.FULL_SERVER_RESPONSE, EventType.SESSION_STARTED);

                // 流式发送字符
                for (char c : text.toCharArray()) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> currentReqParams = new HashMap<>(
                            (Map<String, Object>) request.get("req_params"));
                    currentReqParams.put("text", String.valueOf(c));

                    Map<String, Object> currentRequest = Map.of(
                            "user", request.get("user"),
                            "namespace", request.get("namespace"),
                            "req_params", currentReqParams,
                            "event", EventType.TASK_REQUEST.getValue()
                    );
                    client.sendTaskRequest(objectMapper.writeValueAsBytes(currentRequest), sessionId);
                }

                client.sendFinishSession(sessionId);

                // 接收音频流
                while (true) {
                    Message msg = client.receiveMessage();
                    switch (msg.getType()) {
                        case FULL_SERVER_RESPONSE:
                            break;
                        case AUDIO_ONLY_SERVER:
                            if (msg.getPayload() != null) {
                                audioStream.write(msg.getPayload());
                            }
                            break;
                        default:
                            throw new RuntimeException("收到意外消息: " + msg);
                    }
                    if (msg.getEvent() == EventType.SESSION_FINISHED) {
                        break;
                    }
                }

                // 保存音频
                if (audioStream.size() > 0) {
                    File outputFile = new File(outputDir + fileName);
                    Files.write(outputFile.toPath(), audioStream.toByteArray());
                    System.out.println("✅ 音频已保存到：" + outputFile.getAbsolutePath());
                } else {
                    System.err.println("⚠ 未生成音频：" + fileName);
                }
            }

            client.sendFinishConnection();
        } finally {
            client.closeBlocking();
        }
    }
}
