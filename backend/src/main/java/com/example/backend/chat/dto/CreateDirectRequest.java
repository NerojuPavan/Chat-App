package com.example.backend.chat.dto;

import jakarta.validation.constraints.NotNull;

public record CreateDirectRequest(
		@NotNull Long userId
) {
}
