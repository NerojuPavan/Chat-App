package com.example.backend.chat.dto;

import com.example.backend.chat.entity.ConversationType;
import com.example.backend.dto.UserResponse;
import java.time.Instant;
import java.util.List;

public record ConversationResponse(
		Long id,
		ConversationType type,
		String name,
		List<UserResponse> participants,
		MessageResponse lastMessage,
		long unreadCount,
		Instant createdAt
) {
}
