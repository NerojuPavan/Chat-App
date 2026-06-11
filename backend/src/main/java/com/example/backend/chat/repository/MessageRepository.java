package com.example.backend.chat.repository;

import com.example.backend.chat.entity.Message;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageRepository extends JpaRepository<Message, Long> {

	@Query("""
			SELECT m FROM Message m
			WHERE m.conversation.id = :conversationId
			AND (:beforeId IS NULL OR m.id < :beforeId)
			ORDER BY m.createdAt DESC
			""")
	List<Message> findMessages(
			@Param("conversationId") Long conversationId,
			@Param("beforeId") Long beforeId,
			Pageable pageable
	);

	Optional<Message> findTopByConversationIdOrderByCreatedAtDesc(Long conversationId);

	default Optional<Message> findLastMessage(Long conversationId) {
		return findTopByConversationIdOrderByCreatedAtDesc(conversationId);
	}

	long countByConversationIdAndIdGreaterThan(Long conversationId, Long messageId);
}
