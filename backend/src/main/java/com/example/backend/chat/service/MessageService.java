package com.example.backend.chat.service;

import com.example.backend.chat.dto.MessageResponse;
import com.example.backend.chat.dto.SendMessageRequest;
import com.example.backend.chat.entity.Conversation;
import com.example.backend.chat.entity.Message;
import com.example.backend.chat.repository.MessageRepository;
import com.example.backend.entity.User;
import java.util.Collections;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessageService {

	private final MessageRepository messageRepository;
	private final ConversationService conversationService;
	private final RedisChatBroadcaster chatBroadcaster;

	public MessageService(
			MessageRepository messageRepository,
			ConversationService conversationService,
			RedisChatBroadcaster chatBroadcaster
	) {
		this.messageRepository = messageRepository;
		this.conversationService = conversationService;
		this.chatBroadcaster = chatBroadcaster;
	}

	public List<MessageResponse> getMessages(User currentUser, Long conversationId, Long beforeId, int limit) {
		conversationService.verifyParticipant(conversationId, currentUser.getId());
		List<Message> messages = messageRepository.findMessages(
				conversationId,
				beforeId,
				PageRequest.of(0, limit)
		);
		List<MessageResponse> responses = messages.stream().map(MessageResponse::from).toList();
		Collections.reverse(responses);
		return responses;
	}

	@Transactional
	public MessageResponse sendMessage(User currentUser, Long conversationId, SendMessageRequest request) {
		conversationService.verifyParticipant(conversationId, currentUser.getId());
		Conversation conversation = conversationService.getConversation(conversationId);
		Message message = new Message(conversation, currentUser, request.content());
		messageRepository.save(message);
		MessageResponse response = MessageResponse.from(message);
		chatBroadcaster.publishToConversation(conversationId, com.example.backend.chat.dto.ChatEvent.message(response));
		return response;
	}

	@Transactional
	public MessageResponse sendMessage(User currentUser, Long conversationId, String content) {
		return sendMessage(currentUser, conversationId, new SendMessageRequest(content));
	}
}
