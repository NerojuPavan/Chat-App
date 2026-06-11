package com.example.backend.chat.repository;

import com.example.backend.chat.entity.ConversationParticipant;
import com.example.backend.chat.entity.ConversationParticipant.ParticipantId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationParticipantRepository extends JpaRepository<ConversationParticipant, ParticipantId> {

	List<ConversationParticipant> findByConversationId(Long conversationId);

	Optional<ConversationParticipant> findByConversationIdAndUserId(Long conversationId, Long userId);

	boolean existsByConversationIdAndUserId(Long conversationId, Long userId);
}
