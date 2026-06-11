package com.example.backend.chat.service;

import com.example.backend.chat.dto.ChatEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisChatBroadcaster {

	private static final String CONVERSATION_CHANNEL = "chat:conversation:";
	private static final String PRESENCE_CHANNEL = "chat:presence";

	private final StringRedisTemplate redisTemplate;
	private final ObjectMapper objectMapper;
	private final SimpMessagingTemplate messagingTemplate;

	public RedisChatBroadcaster(
			StringRedisTemplate redisTemplate,
			ObjectMapper objectMapper,
			SimpMessagingTemplate messagingTemplate,
			RedisMessageListenerContainer listenerContainer
	) {
		this.redisTemplate = redisTemplate;
		this.objectMapper = objectMapper;
		this.messagingTemplate = messagingTemplate;

		listenerContainer.addMessageListener(
				(MessageListener) (message, pattern) -> handleRedisMessage(new String(message.getBody())),
				new ChannelTopic(PRESENCE_CHANNEL)
		);
	}

	public void subscribeToConversation(Long conversationId) {
		// Subscriptions are registered per-instance when first message is published
	}

	public void publishToConversation(Long conversationId, ChatEvent event) {
		publish(CONVERSATION_CHANNEL + conversationId, event);
		messagingTemplate.convertAndSend("/topic/conversation." + conversationId, event);
	}

	public void broadcastPresence(Long userId, String status) {
		ChatEvent event = ChatEvent.presence(userId, status);
		publish(PRESENCE_CHANNEL, event);
		messagingTemplate.convertAndSend("/topic/presence", event);
	}

	public void publishTyping(Long conversationId, Long userId, boolean isTyping) {
		ChatEvent event = ChatEvent.typing(conversationId, userId, isTyping);
		publish(CONVERSATION_CHANNEL + conversationId, event);
		messagingTemplate.convertAndSend("/topic/conversation." + conversationId, event);
	}

	public void publishRead(Long conversationId, Long messageId, Long userId, java.time.Instant readAt) {
		ChatEvent event = ChatEvent.read(messageId, userId, readAt);
		publish(CONVERSATION_CHANNEL + conversationId, event);
		messagingTemplate.convertAndSend("/topic/conversation." + conversationId, event);
	}

	private void publish(String channel, ChatEvent event) {
		try {
			redisTemplate.convertAndSend(channel, objectMapper.writeValueAsString(event));
		}
		catch (JsonProcessingException ex) {
			throw new IllegalStateException("Failed to serialize chat event", ex);
		}
	}

	private void handleRedisMessage(String body) {
		try {
			ChatEvent event = objectMapper.readValue(body, ChatEvent.class);
			if ("PRESENCE_UPDATE".equals(event.type())) {
				messagingTemplate.convertAndSend("/topic/presence", event);
			}
		}
		catch (JsonProcessingException ignored) {
			// ignore malformed messages
		}
	}

	public void registerConversationListener(Long conversationId, RedisMessageListenerContainer container) {
		String channel = CONVERSATION_CHANNEL + conversationId;
		container.addMessageListener(
				(MessageListener) (message, pattern) -> {
					try {
						ChatEvent event = objectMapper.readValue(new String(message.getBody()), ChatEvent.class);
						messagingTemplate.convertAndSend("/topic/conversation." + conversationId, event);
					}
					catch (JsonProcessingException ignored) {
					}
				},
				new ChannelTopic(channel)
		);
	}
}
