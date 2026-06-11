package com.example.backend.chat.dto;

import java.time.Instant;

public record ChatEvent(
		String type,
		Object payload
) {
	public static ChatEvent message(MessageResponse message) {
		return new ChatEvent("CHAT_MESSAGE", message);
	}

	public static ChatEvent read(Long messageId, Long userId, Instant readAt) {
		return new ChatEvent("MESSAGE_READ", new ReadPayload(messageId, userId, readAt));
	}

	public static ChatEvent presence(Long userId, String status) {
		return new ChatEvent("PRESENCE_UPDATE", new PresencePayload(userId, status));
	}

	public static ChatEvent typing(Long conversationId, Long userId, boolean isTyping) {
		return new ChatEvent("TYPING", new TypingPayload(conversationId, userId, isTyping));
	}

	public record ReadPayload(Long messageId, Long userId, Instant readAt) {
	}

	public record PresencePayload(Long userId, String status) {
	}

	public record TypingPayload(Long conversationId, Long userId, boolean isTyping) {
	}
}
