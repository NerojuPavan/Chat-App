package com.example.backend.chat.service;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class PresenceService {

	private static final String KEY_PREFIX = "presence:user:";
	private static final Duration TTL = Duration.ofSeconds(60);

	private final StringRedisTemplate redisTemplate;
	private final RedisChatBroadcaster chatBroadcaster;

	public PresenceService(StringRedisTemplate redisTemplate, RedisChatBroadcaster chatBroadcaster) {
		this.redisTemplate = redisTemplate;
		this.chatBroadcaster = chatBroadcaster;
	}

	public void setOnline(Long userId) {
		redisTemplate.opsForValue().set(KEY_PREFIX + userId, "ONLINE", TTL);
		chatBroadcaster.broadcastPresence(userId, "ONLINE");
	}

	public void setOffline(Long userId) {
		redisTemplate.delete(KEY_PREFIX + userId);
		chatBroadcaster.broadcastPresence(userId, "OFFLINE");
	}

	public void heartbeat(Long userId) {
		redisTemplate.opsForValue().set(KEY_PREFIX + userId, "ONLINE", TTL);
	}

	public boolean isOnline(Long userId) {
		return Boolean.TRUE.equals(redisTemplate.hasKey(KEY_PREFIX + userId));
	}

	public Map<Long, Boolean> getPresence(List<Long> userIds) {
		Map<Long, Boolean> result = new HashMap<>();
		for (Long userId : userIds) {
			result.put(userId, isOnline(userId));
		}
		return result;
	}
}
