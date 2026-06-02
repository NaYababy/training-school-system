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


public class Main {


    // 定义TTS服务的WebSocket请求地址
    private static final String ENDPOINT = "wss://openspeech.bytedance.com/api/v3/tts/bidirection";

    // 创建Jackson的ObjectMapper实例，用于处理JSON数据的序列化和反序列化
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 根据语音类型获取对应的资源ID
     *
     * @param voice 语音类型字符串（如"zh_male_beijingxiaoye_emo_v2_mars_bigtts"）
     * @return 对应的资源ID（火山引擎TTS服务所需的标识）
     */
    public static String voiceToResourceId(String voice) {
        // 根据实际需求，将不同的语音类型映射到对应的资源ID
        if (voice.startsWith("S_")) {  // 如果语音类型以"S_"开头
            return "volc.megatts.default";  // 返回对应的资源ID
        }
        // 默认资源ID
        return "volc.service_type.10029";
    }

    public static void main(String[] args) throws Exception {
        // 配置TTS服务所需的参数
        String appId = "8163930363";  // 应用ID（从火山引擎控制台获取）必要
        String accessToken = "KJ5qvBU8yHr3gHY_rhSYBMY1FFPvdJo2";  // 访问令牌（从火山引擎控制台获取）必要
        String resourceId = "volc.service_type.10029";  // 资源ID（标识TTS服务的具体资源） 可以通过音色获取
        String voice = "ICL_zh_female_yilin_tob";  // 语音类型（指定发音人）
        String text = "一，二，三，四，五，六，七，八，九，十";  // 需要转换为语音的文本
        String encoding = "wav";  // 音频编码格式（默认mp3）

        // 校验必要参数（appId和accessToken不能为空）
        if (appId.isEmpty() || accessToken.isEmpty()) {
            throw new IllegalArgumentException("请设置appId和accessToken系统属性");
        }

        // 设置WebSocket请求头（包含认证信息和资源标识）
        Map<String, String> headers = Map.of(
                "X-Api-App-Key", appId,  // 应用密钥（认证用）
                "X-Api-Access-Key", accessToken,  // 访问密钥（认证用）
                "X-Api-Resource-Id", resourceId.isEmpty() ? voiceToResourceId(voice) : resourceId,  // 资源ID（若为空则通过语音类型获取）
                "X-Api-Connect-Id", UUID.randomUUID().toString());  // 连接唯一标识（随机生成）

        // 创建WebSocket客户端实例，传入服务地址和请求头
        SpeechWebSocketClient client = new SpeechWebSocketClient(new URI(ENDPOINT), headers);
        try {
            // 阻塞式连接TTS服务，直到连接成功或超时
            client.connectBlocking();

            // 构建基础请求参数（用户信息、命名空间、TTS配置等）
            Map<String, Object> request = Map.of(
                    "user", Map.of("uid", UUID.randomUUID().toString()),  // 用户唯一标识（随机生成）
                    "namespace", "BidirectionalTTS",  // 命名空间（固定为双向TTS服务的标识）
                    "req_params", Map.of(  // TTS请求参数
                            "speaker", voice,  // 发音人
                            "audio_params", Map.of(  // 音频参数
                                    "format", encoding,  // 音频格式
                                    "sample_rate", 24000,  // 采样率（24000Hz）
                                    "enable_timestamp", true),  // 是否启用时间戳
                            // 附加参数（需要序列化为JSON字符串）
                            "additions", objectMapper.writeValueAsString(Map.of(
                                    "disable_markdown_filter", false))));  // 是否禁用markdown过滤（这里禁用）

            // 发送"启动连接"消息到TTS服务
            client.sendStartConnection();
            // 等待服务端返回"连接已启动"的响应消息（阻塞直到收到对应消息）
            client.waitForMessage(MsgType.FULL_SERVER_RESPONSE, EventType.CONNECTION_STARTED);

            // 将文本按"。"分割为多个句子（逐句处理）
            String[] sentences = text.split("。");
            boolean audioReceived = false;  // 标记是否收到音频数据
            for (int i = 0; i < sentences.length; i++) {
                // 跳过空句子（处理分割后可能出现的空字符串）
                if (sentences[i].trim().isEmpty()) {
                    continue;
                }

                // 生成当前会话的唯一ID
                String sessionId = UUID.randomUUID().toString();
                // 创建字节数组输出流，用于临时存储当前句子的音频数据
                ByteArrayOutputStream audioStream = new ByteArrayOutputStream();

                // 构建"启动会话"的请求参数
                Map<String, Object> startReq = Map.of(
                        "user", request.get("user"),  // 用户信息（复用基础参数）
                        "namespace", request.get("namespace"),  // 命名空间（复用）
                        "req_params", request.get("req_params"),  // TTS参数（复用）
                        "event", EventType.START_SESSION.getValue());  // 事件类型：启动会话
                // 发送"启动会话"消息，并指定当前会话ID
                client.sendStartSession(objectMapper.writeValueAsBytes(startReq), sessionId);
                // 等待服务端返回"会话已启动"的响应消息
                client.waitForMessage(MsgType.FULL_SERVER_RESPONSE, EventType.SESSION_STARTED);

                // 逐个字符发送当前句子（模拟流式输入）
                for (char c : sentences[i].toCharArray()) {
                    // 复制基础请求参数中的req_params，用于构建当前字符的请求
                    @SuppressWarnings("unchecked")
                    Map<String, Object> currentReqParams = new HashMap<>(
                            (Map<String, Object>) request.get("req_params"));
                    // 设置当前要转换的文本（单个字符）
                    currentReqParams.put("text", String.valueOf(c));

                    // 构建当前字符的请求参数
                    Map<String, Object> currentRequest = Map.of(
                            "user", request.get("user"),  // 用户信息
                            "namespace", request.get("namespace"),  // 命名空间
                            "req_params", currentReqParams,  // 包含当前字符的参数
                            "event", EventType.TASK_REQUEST.getValue());  // 事件类型：任务请求

                    // 发送当前字符的任务请求，指定会话ID
                    client.sendTaskRequest(objectMapper.writeValueAsBytes(currentRequest), sessionId);
                }

                // 发送"结束会话"消息，告知服务端当前句子已发送完毕
                client.sendFinishSession(sessionId);

                // 循环接收服务端返回的消息，直到会话结束
                while (true) {
                    // 获取一条消息
                    Message msg = client.receiveMessage();
                    // 根据消息类型处理
                    switch (msg.getType()) {
                        case FULL_SERVER_RESPONSE:
                            // 处理完整的服务端响应（如状态通知），此处暂不做额外处理
                            break;
                        case AUDIO_ONLY_SERVER:
                            // 处理仅包含音频的响应消息
                            // 标记已收到音频数据（首次收到非空音频时）
                            if (!audioReceived && audioStream.size() > 0) {
                                audioReceived = true;
                            }
                            // 如果消息包含音频数据，写入临时输出流
                            if (msg.getPayload() != null) {
                                audioStream.write(msg.getPayload());
                            }
                            break;
                        default:
                            // 遇到未知消息类型，抛出异常
                            throw new RuntimeException("收到意外消息: " + msg);
                    }
                    // 如果收到"会话已完成"事件，退出循环（当前句子处理完毕）
                    if (msg.getEvent() == EventType.SESSION_FINISHED) {
                        break;
                    }
                }

                // 如果当前句子有音频数据，保存到文件
                if (audioStream.size() > 0) {
                    // 生成文件名（格式：语音类型_会话索引.编码格式）
                    String fileName = String.format("%s_session_%d.%s", voice, i, encoding);
                    // 将音频数据写入文件
                    Files.write(new File(fileName).toPath(), audioStream.toByteArray());
                    // 记录日志：音频文件保存路径
                    System.out.println("音频已保存到文件: "+fileName);
                }
            }

            // 如果未收到任何音频数据，抛出异常
            if (!audioReceived) {
                throw new RuntimeException("未收到任何音频数据");
            }

            // 发送"结束连接"消息，告知服务端所有任务已完成
            client.sendFinishConnection();
        } finally {
            // 无论是否发生异常，都阻塞式关闭WebSocket连接
            client.closeBlocking();
        }
    }
}