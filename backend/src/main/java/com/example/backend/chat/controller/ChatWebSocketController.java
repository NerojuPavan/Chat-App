package com.example.backend.chat.controller;

import com.example.backend.chat.dto.ChatEvent;
import com.example.backend.chat.dto.SendMessageRequest;
import com.example.backend.chat.service.MessageService;
import com.example.backend.chat.service.PresenceService;
import com.example.backend.chat.service.ReadReceiptService;
import com.example.backend.chat.service.RedisChatBroadcaster;
import com.example.backend.entity.User;
import com.example.backend.security.UserPrincipal;
import com.example.backend.chat.dto.MarkReadRequest;
import java.security.Principal;
import java.util.Map;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
public class ChatWebSocketController {

	private final MessageService messageService;
	private final ReadReceiptService readReceiptService;
	private final PresenceService presenceService;
	private final RedisChatBroadcaster chatBroadcaster;

	public ChatWebSocketController(
			MessageService messageService,
			ReadReceiptService readReceiptService,
			PresenceService presenceService,
			RedisChatBroadcaster chatBroadcaster
	) {
		this.messageService = messageService;
		this.readReceiptService = readReceiptService;
		this.presenceService = presenceService;
		this.chatBroadcaster = chatBroadcaster;
	}

	@MessageMapping("/chat.send")
	public void sendMessage(Principal principal, @Payload Map<String, Object> payload) {
		User user = getUser(principal);
		Long conversationId = Long.valueOf(payload.get("conversationId").toString());
		String content = payload.get("content").toString();
		messageService.sendMessage(user, conversationId, new SendMessageRequest(content));
	}

	@MessageMapping("/chat.read")
	public void markRead(Principal principal, @Payload Map<String, Object> payload) {
		User user = getUser(principal);
		Long conversationId = Long.valueOf(payload.get("conversationId").toString());
		Long messageId = Long.valueOf(payload.get("messageId").toString());
		readReceiptService.markRead(user, conversationId, new MarkReadRequest(messageId));
	}

	@MessageMapping("/chat.typing")
	public void typing(Principal principal, @Payload Map<String, Object> payload) {
		User user = getUser(principal);
		Long conversationId = Long.valueOf(payload.get("conversationId").toString());
		boolean isTyping = Boolean.parseBoolean(payload.get("isTyping").toString());
		chatBroadcaster.publishTyping(conversationId, user.getId(), isTyping);
	}

	@MessageMapping("/chat.heartbeat")
	public void heartbeat(Principal principal) {
		User user = getUser(principal);
		presenceService.heartbeat(user.getId());
	}

	@MessageMapping("/chat.connect")
	public void connect(Principal principal) {
		User user = getUser(principal);
		presenceService.setOnline(user.getId());
	}

	@MessageMapping("/chat.disconnect")
	public void disconnect(Principal principal) {
		User user = getUser(principal);
		presenceService.setOffline(user.getId());
	}

	private User getUser(Principal principal) {
		UserPrincipal userPrincipal = (UserPrincipal) ((org.springframework.security.authentication.UsernamePasswordAuthenticationToken) principal).getPrincipal();
		return userPrincipal.getUser();
	}
}
