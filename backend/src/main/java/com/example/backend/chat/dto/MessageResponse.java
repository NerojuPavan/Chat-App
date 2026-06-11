package com.example.backend.chat.dto;

import com.example.backend.chat.entity.Message;
import com.example.backend.dto.UserResponse;
import java.time.Instant;

public record MessageResponse(
		Long id,
		Long conversationId,
		UserResponse sender,
		String content,
		Instant createdAt
) {
	public static MessageResponse from(Message message) {
		return new MessageResponse(
				message.getId(),
				message.getConversation().getId(),
				UserResponse.from(message.getSender()),
				message.getContent(),
				message.getCreatedAt()
		);
	}
}
