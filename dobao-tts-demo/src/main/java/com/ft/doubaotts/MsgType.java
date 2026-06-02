package com.ft.doubaotts;
// 声明当前类所在的包，属于语音协议模块，用于定义协议相关的枚举和类

import lombok.Getter;
// 导入Lombok的Getter注解，用于自动为字段生成getter方法

@Getter
// Lombok注解：自动为枚举类中的value字段生成getter方法（即getValue()）
public enum MsgType {
    // 枚举常量：无效的消息类型，对应字节值为0（用于初始化或错误场景）
    INVALID((byte) 0),

    // 枚举常量：客户端发送的完整请求消息（包含完整业务数据），二进制值0b1（十进制1）
    FULL_CLIENT_REQUEST((byte) 0b1),

    // 枚举常量：客户端发送的仅包含音频的消息，二进制值0b10（十进制2）
    AUDIO_ONLY_CLIENT((byte) 0b10),

    // 枚举常量：服务端返回的完整响应消息（包含业务状态和数据），二进制值0b1001（十进制9）
    FULL_SERVER_RESPONSE((byte) 0b1001),

    // 枚举常量：服务端返回的仅包含音频的消息，二进制值0b1011（十进制11）
    AUDIO_ONLY_SERVER((byte) 0b1011),

    // 枚举常量：服务端返回的前端处理结果消息，二进制值0b1100（十进制12）
    FRONT_END_RESULT_SERVER((byte) 0b1100),

    // 枚举常量：错误消息（客户端或服务端发生错误时使用），二进制值0b1111（十进制15）
    ERROR((byte) 0b1111);

    // 存储每个消息类型对应的字节标识（协议中用该值区分消息类型）
    private final byte value;

    // 枚举构造方法：初始化时为每个枚举常量设置对应的字节值
    MsgType(byte value) {
        this.value = value;
    }

    // 静态方法：根据字节值获取对应的MsgType枚举实例
    // 用于将网络传输中收到的字节值转换为Java枚举对象，便于逻辑处理
    public static MsgType fromValue(int value) {
        // 遍历所有枚举常量，查找字节值匹配的实例
        for (MsgType type : MsgType.values()) {
            if (type.value == value) {
                return type;
            }
        }
        // 若未找到匹配的枚举常量，抛出异常（表示收到未知的消息类型）
        throw new IllegalArgumentException("Unknown MsgType value: " + value);
    }
}