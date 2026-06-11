package com.example.backend.security;

import com.example.backend.config.JwtProperties;
import java.time.Duration;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RefreshTokenService {

	private static final String KEY_PREFIX = "refresh:";

	private final StringRedisTemplate redisTemplate;
	private final JwtProperties jwtProperties;

	public RefreshTokenService(StringRedisTemplate redisTemplate, JwtProperties jwtProperties) {
		this.redisTemplate = redisTemplate;
		this.jwtProperties = jwtProperties;
	}

	public String createRefreshToken(Long userId) {
		String token = UUID.randomUUID().toString();
		String key = KEY_PREFIX + token;
		Duration ttl = Duration.ofMillis(jwtProperties.refreshTokenExpirationMs());
		redisTemplate.opsForValue().set(key, String.valueOf(userId), ttl);
		return token;
	}

	public Long validateAndGetUserId(String refreshToken) {
		String userId = redisTemplate.opsForValue().get(KEY_PREFIX + refreshToken);
		if (userId == null) {
			return null;
		}
		return Long.parseLong(userId);
	}

	public void revokeRefreshToken(String refreshToken) {
		redisTemplate.delete(KEY_PREFIX + refreshToken);
	}

	public void revokeAllForUser(Long userId) {
		// On logout we revoke the specific token passed by the client.
	}
}
