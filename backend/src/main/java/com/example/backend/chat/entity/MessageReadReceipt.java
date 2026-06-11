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
@Table(name = "message_read_receipts")
@IdClass(MessageReadReceipt.ReceiptId.class)
public class MessageReadReceipt {

	@Id
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "message_id")
	private Message message;

	@Id
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	@Column(nullable = false)
	private Instant readAt = Instant.now();

	protected MessageReadReceipt() {
	}

	public MessageReadReceipt(Message message, User user) {
		this.message = message;
		this.user = user;
	}

	public Message getMessage() {
		return message;
	}

	public User getUser() {
		return user;
	}

	public Instant getReadAt() {
		return readAt;
	}

	public static class ReceiptId implements Serializable {
		private Long message;
		private Long user;

		public ReceiptId() {
		}

		public ReceiptId(Long message, Long user) {
			this.message = message;
			this.user = user;
		}

		@Override
		public boolean equals(Object o) {
			if (this == o) return true;
			if (!(o instanceof ReceiptId that)) return false;
			return message.equals(that.message) && user.equals(that.user);
		}

		@Override
		public int hashCode() {
			return message.hashCode() + user.hashCode();
		}
	}
}
