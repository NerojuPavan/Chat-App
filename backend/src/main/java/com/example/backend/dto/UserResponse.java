package com.example.backend.dto;

import com.example.backend.entity.AuthProvider;
import com.example.backend.entity.User;
import java.time.Instant;

public record UserResponse(
		Long id,
		String email,
		String firstName,
		String lastName,
		Instant createdAt,
		AuthProvider authProvider,
		String avatarUrl
) {
	public static UserResponse from(User user) {
		return new UserResponse(
				user.getId(),
				user.getEmail(),
				user.getFirstName(),
				user.getLastName(),
				user.getCreatedAt(),
				user.getAuthProvider(),
				user.getAvatarUrl()
		);
	}
}
