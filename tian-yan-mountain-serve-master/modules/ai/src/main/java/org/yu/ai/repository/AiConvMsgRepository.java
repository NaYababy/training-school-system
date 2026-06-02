package org.yu.ai.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import org.yu.ai.domain.document.AiConversationMessages;

@Repository
public interface AiConvMsgRepository extends MongoRepository<AiConversationMessages, String> {

}
