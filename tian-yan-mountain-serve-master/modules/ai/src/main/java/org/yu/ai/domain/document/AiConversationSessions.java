package org.yu.ai.domain.document;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@Document(collection = "ai_conversation_sessions")
public class AiConversationSessions {

    /**ID*/
    @Id
    private String id;

    /**用户ID*/
    private String userId;

    /**会话标题*/
    private String sessionTitle;

    /**AgentID*/
    private String agentId;

    /**最后消息时间*/
    private LocalDateTime lastMessageTime;

    /**消息总数*/
    private Integer messageCount;

    /**创建时间*/
    private LocalDateTime createTime;

    /**更新时间*/
    private LocalDateTime updateTime;
}
