package com.example.backend.chat.repository;

import com.example.backend.chat.entity.Conversation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

	@Query("""
			SELECT c FROM Conversation c
			JOIN c.participants p
			WHERE p.user.id = :userId
			ORDER BY c.createdAt DESC
			""")
	List<Conversation> findByParticipantUserId(@Param("userId") Long userId);

	@Query("""
			SELECT c FROM Conversation c
			JOIN c.participants p1
			JOIN c.participants p2
			WHERE c.type = com.example.backend.chat.entity.ConversationType.DIRECT
			AND p1.user.id = :userA AND p2.user.id = :userB
			""")
	Optional<Conversation> findDirectConversation(@Param("userA") Long userA, @Param("userB") Long userB);
}
