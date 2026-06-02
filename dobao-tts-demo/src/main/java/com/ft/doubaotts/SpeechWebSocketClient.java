package com.ft.doubaotts;
// 声明当前类所在的包，属于语音协议模块，用于实现与语音服务的WebSocket通信

import lombok.extern.slf4j.Slf4j;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
// 导入基于链表的阻塞队列实现，作为消息缓存的具体容器

@Slf4j
// Lombok注解：自动生成日志对象log，用于打印日志
public class SpeechWebSocketClient extends WebSocketClient {
    // 阻塞队列：用于缓存从服务端接收的Message对象（线程安全，支持多线程生产/消费）
    private final BlockingQueue<Message> messageQueue = new LinkedBlockingQueue<>();

    // 构造方法：初始化WebSocket客户端
    // 参数1：serverUri - 语音服务的WebSocket地址（如wss://xxx）
    // 参数2：headers - 连接所需的请求头（如认证信息、资源ID等）
    public SpeechWebSocketClient(URI serverUri, Map<String, String> headers) {
        super(serverUri, headers); // 调用父类构造方法，传入地址和请求头
    }

    // 重写父类方法：当WebSocket连接成功建立时触发
    @Override
    public void onOpen(ServerHandshake handshakedata) {
        // 打印连接建立日志，包含服务端返回的日志ID（x-tt-logid，用于问题排查）
        log.info("WebSocket connection established, Logid: {}", handshakedata.getFieldValue("x-tt-logid"));
    }

    // 重写父类方法：当收到服务端发送的文本消息时触发（本协议中不期望文本消息，故警告）
    @Override
    public void onMessage(String message) {
        // 打印警告日志：收到意外的文本消息（协议中主要使用二进制消息）
        log.warn("Received unexpected text message: {}", message);
    }

    // 重写父类方法：当收到服务端发送的二进制消息时触发（核心消息处理逻辑）
    @Override
    public void onMessage(ByteBuffer bytes) {
        try {
            // 1. 将二进制数据（ByteBuffer）转换为字节数组，解析为Message对象（调用Message的反序列化方法）
            Message message = Message.unmarshal(bytes.array());
            // 2. 将解析后的Message放入阻塞队列，供其他线程（如业务线程）获取处理
            messageQueue.put(message);
        } catch (Exception e) {
            // 解析消息失败时打印错误日志
            log.error("Failed to parse message", e);
        }
    }

    // 重写父类方法：当WebSocket连接关闭时触发
    @Override
    public void onClose(int code, String reason, boolean remote) {
        // 打印连接关闭日志：包含状态码、原因、是否由服务端主动关闭
        log.info("WebSocket connection closed: code={}, reason={}, remote={}", code, reason, remote);
    }

    // 重写父类方法：当WebSocket连接发生错误时触发
    @Override
    public void onError(Exception ex) {
        // 打印错误日志：记录连接过程中的异常（如网络错误、认证失败等）
        log.error("WebSocket error", ex);
    }

    // 发送"启动连接"消息（协议第一步：通知服务端开始建立连接）
    public void sendStartConnection() throws Exception {
        // 1. 创建消息对象：类型为客户端完整请求（FULL_CLIENT_REQUEST），包含事件标识（WITH_EVENT）
        Message message = new Message(MsgType.FULL_CLIENT_REQUEST, MsgTypeFlagBits.WITH_EVENT);
        // 2. 设置事件类型：启动连接（START_CONNECTION）
        message.setEvent(EventType.START_CONNECTION);
        // 3. 设置消息负载：空JSON对象（"{}"），部分协议中启动连接无需额外数据
        message.setPayload("{}".getBytes());
        // 4. 发送消息（序列化后发送）
        sendMessage(message);
    }

    // 发送"结束连接"消息（协议最后一步：通知服务端关闭连接）
    public void sendFinishConnection() throws Exception {
        // 1. 创建消息对象：类型为客户端完整请求，包含事件标识
        Message message = new Message(MsgType.FULL_CLIENT_REQUEST, MsgTypeFlagBits.WITH_EVENT);
        // 2. 设置事件类型：结束连接（FINISH_CONNECTION）
        message.setEvent(EventType.FINISH_CONNECTION);
        // 3. 发送消息
        sendMessage(message);
    }

    // 发送"启动会话"消息（开始一个新的TTS会话，如处理一段文本）
    // 参数1：payload - 会话配置数据（序列化后的JSON字节数组，包含语音类型、采样率等）
    // 参数2：sessionId - 会话唯一标识（用于区分不同会话）
    public void sendStartSession(byte[] payload, String sessionId) throws Exception {
        // 1. 创建消息对象：客户端完整请求+包含事件
        Message message = new Message(MsgType.FULL_CLIENT_REQUEST, MsgTypeFlagBits.WITH_EVENT);
        // 2. 设置事件类型：启动会话（START_SESSION）
        message.setEvent(EventType.START_SESSION);
        // 3. 设置会话ID（绑定当前消息到指定会话）
        message.setSessionId(sessionId);
        // 4. 设置负载数据（会话配置）
        message.setPayload(payload);
        // 5. 发送消息
        sendMessage(message);
    }

    // 发送"结束会话"消息（通知服务端当前会话处理完毕）
    // 参数：sessionId - 要结束的会话ID
    public void sendFinishSession(String sessionId) throws Exception {
        // 1. 创建消息对象：客户端完整请求+包含事件
        Message message = new Message(MsgType.FULL_CLIENT_REQUEST, MsgTypeFlagBits.WITH_EVENT);
        // 2. 设置事件类型：结束会话（FINISH_SESSION）
        message.setEvent(EventType.FINISH_SESSION);
        // 3. 绑定会话ID
        message.setSessionId(sessionId);
        // 4. 设置空负载
        message.setPayload("{}".getBytes());
        // 5. 发送消息
        sendMessage(message);
    }

    // 发送"任务请求"消息（向服务端发送文本数据，请求转换为语音）
    // 参数1：payload - 文本数据（序列化后的JSON字节数组，包含待转换文本）
    // 参数2：sessionId - 所属会话ID
    public void sendTaskRequest(byte[] payload, String sessionId) throws Exception {
        // 1. 创建消息对象：客户端完整请求+包含事件
        Message message = new Message(MsgType.FULL_CLIENT_REQUEST, MsgTypeFlagBits.WITH_EVENT);
        // 2. 设置事件类型：任务请求（TASK_REQUEST）
        message.setEvent(EventType.TASK_REQUEST);
        // 3. 绑定会话ID
        message.setSessionId(sessionId);
        // 4. 设置负载数据（待转换的文本）
        message.setPayload(payload);
        // 5. 发送消息
        sendMessage(message);
    }

    // 发送通用的客户端完整消息（适用于未定义的其他客户端请求场景）
    // 参数：payload - 消息负载数据
    public void sendFullClientMessage(byte[] payload) throws Exception {
        // 1. 创建消息对象：客户端完整请求+无序列标识（NO_SEQ）
        Message message = new Message(MsgType.FULL_CLIENT_REQUEST, MsgTypeFlagBits.NO_SEQ);
        // 2. 设置负载数据
        message.setPayload(payload);
        // 3. 发送消息
        sendMessage(message);
    }

    // 发送消息的通用方法（将Message对象序列化后发送）
    // 参数：message - 要发送的消息对象
    public void sendMessage(Message message) throws Exception {
        // 打印发送日志：记录发送的消息内容
        log.info("Send: {}", message);
        // 1. 将Message对象序列化为字节数组（调用marshal方法，按协议格式编码）
        // 2. 调用父类的send方法发送字节数据
        send(message.marshal());
    }

    // 从消息队列中获取一条消息（阻塞等待，直到有消息可用）
    public Message receiveMessage() throws InterruptedException {
        // 从阻塞队列中取出一条消息（若队列为空，当前线程会阻塞等待）
        Message message = messageQueue.take();
        // 打印接收日志：记录收到的消息内容
        log.info("Receive: {}", message);
        // 返回获取的消息
        return message;
    }

    // 等待特定类型和事件的消息（用于同步等待服务端的响应）
    // 参数1：type - 期望的消息类型（如FULL_SERVER_RESPONSE）
    // 参数2：event - 期望的事件类型（如CONNECTION_STARTED）
    public Message waitForMessage(MsgType type, EventType event) throws InterruptedException {
        while (true) { // 循环等待，直到收到目标消息
            // 获取一条消息
            Message message = receiveMessage();
            // 检查消息类型和事件类型是否匹配期望
            if (message.getType() == type && message.getEvent() == event) {
                // 匹配则返回该消息
                return message;
            } else {
                // 不匹配则抛出异常（协议交互中不期望的消息）
                throw new RuntimeException("Unexpected message: " + message);
            }
        }
    }
}