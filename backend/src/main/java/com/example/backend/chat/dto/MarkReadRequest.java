package com.example.backend.chat.dto;

import jakarta.validation.constraints.NotNull;

public record MarkReadRequest(
		@NotNull Long messageId
) {
}
