package com.example.backend.chat.dto;

import jakarta.validation.constraints.NotBlank;

public record SendMessageRequest(
		@NotBlank String content
) {
}
