package com.example.backend.chat.service;

import com.example.backend.chat.dto.MarkReadRequest;
import com.example.backend.chat.entity.ConversationParticipant;
import com.example.backend.chat.entity.Message;
import com.example.backend.chat.entity.MessageReadReceipt;
import com.example.backend.chat.repository.ConversationParticipantRepository;
import com.example.backend.chat.repository.MessageReadReceiptRepository;
import com.example.backend.chat.repository.MessageRepository;
import com.example.backend.entity.User;
import com.example.backend.exception.ForbiddenException;
import com.example.backend.exception.NotFoundException;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReadReceiptService {

	private final ConversationParticipantRepository participantRepository;
	private final MessageRepository messageRepository;
	private final MessageReadReceiptRepository receiptRepository;
	private final ConversationService conversationService;
	private final RedisChatBroadcaster chatBroadcaster;

	public ReadReceiptService(
			ConversationParticipantRepository participantRepository,
			MessageRepository messageRepository,
			MessageReadReceiptRepository receiptRepository,
			ConversationService conversationService,
			RedisChatBroadcaster chatBroadcaster
	) {
		this.participantRepository = participantRepository;
		this.messageRepository = messageRepository;
		this.receiptRepository = receiptRepository;
		this.conversationService = conversationService;
		this.chatBroadcaster = chatBroadcaster;
	}

	@Transactional
	public void markRead(User currentUser, Long conversationId, MarkReadRequest request) {
		conversationService.verifyParticipant(conversationId, currentUser.getId());
		Message message = messageRepository.findById(request.messageId())
				.orElseThrow(() -> new NotFoundException("Message not found"));

		if (!message.getConversation().getId().equals(conversationId)) {
			throw new NotFoundException("Message not in conversation");
		}

		ConversationParticipant participant = participantRepository
				.findByConversationIdAndUserId(conversationId, currentUser.getId())
				.orElseThrow(ForbiddenException::new);

		Long currentLastRead = participant.getLastReadMessageId();
		if (currentLastRead == null || request.messageId() > currentLastRead) {
			participant.setLastReadMessageId(request.messageId());
			participantRepository.save(participant);
		}

		if (!receiptRepository.existsById(new MessageReadReceipt.ReceiptId(request.messageId(), currentUser.getId()))) {
			receiptRepository.save(new MessageReadReceipt(message, currentUser));
			Instant readAt = Instant.now();
			chatBroadcaster.publishRead(conversationId, request.messageId(), currentUser.getId(), readAt);
		}
	}
}
