package org.yu.ai.domain.document;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Document(collection = "ai_conversation_messages")
public class AiConversationMessages {

    @Id
    private String id;

    /**关联会话ID*/
    private String sessionId;

    /**角色：1-用户，2-AI*/
    private Integer role;

    /**消息内容*/
    private String content;

    /**扩展属性*/
    private Map<String, Object> extAttr;

    /**发送时间*/
    private LocalDateTime sendTime;

}
