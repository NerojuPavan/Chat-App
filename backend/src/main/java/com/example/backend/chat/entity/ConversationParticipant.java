package com.example.backend.chat.entity;

import com.example.backend.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "conversation_participants")
@IdClass(ConversationParticipant.ParticipantId.class)
public class ConversationParticipant {

	@Id
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "conversation_id")
	private Conversation conversation;

	@Id
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	@Column(nullable = false, updatable = false)
	private Instant joinedAt = Instant.now();

	@Column
	private Long lastReadMessageId;

	protected ConversationParticipant() {
	}

	public ConversationParticipant(Conversation conversation, User user) {
		this.conversation = conversation;
		this.user = user;
	}

	public Conversation getConversation() {
		return conversation;
	}

	public User getUser() {
		return user;
	}

	public Instant getJoinedAt() {
		return joinedAt;
	}

	public Long getLastReadMessageId() {
		return lastReadMessageId;
	}

	public void setLastReadMessageId(Long lastReadMessageId) {
		this.lastReadMessageId = lastReadMessageId;
	}

	public static class ParticipantId implements Serializable {
		private Long conversation;
		private Long user;

		public ParticipantId() {
		}

		public ParticipantId(Long conversation, Long user) {
			this.conversation = conversation;
			this.user = user;
		}

		@Override
		public boolean equals(Object o) {
			if (this == o) return true;
			if (!(o instanceof ParticipantId that)) return false;
			return conversation.equals(that.conversation) && user.equals(that.user);
		}

		@Override
		public int hashCode() {
			return conversation.hashCode() + user.hashCode();
		}
	}
}
