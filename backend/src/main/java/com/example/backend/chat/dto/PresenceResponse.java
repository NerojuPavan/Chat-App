package com.example.backend.chat.dto;

import java.util.Map;

public record PresenceResponse(
		Map<Long, Boolean> online
) {
}
