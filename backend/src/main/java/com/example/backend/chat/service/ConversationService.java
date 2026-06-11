package com.example.backend.chat.service;

import com.example.backend.chat.dto.ConversationResponse;
import com.example.backend.chat.dto.CreateGroupRequest;
import com.example.backend.chat.dto.MessageResponse;
import com.example.backend.chat.entity.Conversation;
import com.example.backend.chat.entity.ConversationParticipant;
import com.example.backend.chat.entity.ConversationType;
import com.example.backend.chat.repository.ConversationParticipantRepository;
import com.example.backend.chat.repository.ConversationRepository;
import com.example.backend.chat.repository.MessageRepository;
import com.example.backend.dto.UserResponse;
import com.example.backend.entity.User;
import com.example.backend.exception.ForbiddenException;
import com.example.backend.exception.NotFoundException;
import com.example.backend.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConversationService {

	private final ConversationRepository conversationRepository;
	private final ConversationParticipantRepository participantRepository;
	private final MessageRepository messageRepository;
	private final UserRepository userRepository;

	public ConversationService(
			ConversationRepository conversationRepository,
			ConversationParticipantRepository participantRepository,
			MessageRepository messageRepository,
			UserRepository userRepository
	) {
		this.conversationRepository = conversationRepository;
		this.participantRepository = participantRepository;
		this.messageRepository = messageRepository;
		this.userRepository = userRepository;
	}

	public List<ConversationResponse> listConversations(User currentUser) {
		List<Conversation> conversations = conversationRepository.findByParticipantUserId(currentUser.getId());
		List<ConversationResponse> responses = new ArrayList<>();
		for (Conversation conversation : conversations) {
			responses.add(toResponse(conversation, currentUser.getId()));
		}
		return responses;
	}

	@Transactional
	public ConversationResponse findOrCreateDirect(User currentUser, Long otherUserId) {
		if (currentUser.getId().equals(otherUserId)) {
			throw new ForbiddenException();
		}
		User otherUser = userRepository.findById(otherUserId)
				.orElseThrow(() -> new NotFoundException("User not found"));

		Conversation conversation = conversationRepository
				.findDirectConversation(currentUser.getId(), otherUserId)
				.orElseGet(() -> createDirectConversation(currentUser, otherUser));

		return toResponse(conversation, currentUser.getId());
	}

	@Transactional
	public ConversationResponse createGroup(User currentUser, CreateGroupRequest request) {
		Conversation conversation = new Conversation(ConversationType.GROUP, request.name(), currentUser);
		conversationRepository.save(conversation);

		List<Long> memberIds = new ArrayList<>(request.memberIds());
		if (!memberIds.contains(currentUser.getId())) {
			memberIds.add(currentUser.getId());
		}

		for (Long memberId : memberIds) {
			User member = userRepository.findById(memberId)
					.orElseThrow(() -> new NotFoundException("User not found: " + memberId));
			participantRepository.save(new ConversationParticipant(conversation, member));
		}

		return toResponse(conversation, currentUser.getId());
	}

	public void verifyParticipant(Long conversationId, Long userId) {
		if (!participantRepository.existsByConversationIdAndUserId(conversationId, userId)) {
			throw new ForbiddenException();
		}
	}

	public Conversation getConversation(Long conversationId) {
		return conversationRepository.findById(conversationId)
				.orElseThrow(() -> new NotFoundException("Conversation not found"));
	}

	private Conversation createDirectConversation(User userA, User userB) {
		Conversation conversation = new Conversation(ConversationType.DIRECT, null, userA);
		conversationRepository.save(conversation);
		participantRepository.save(new ConversationParticipant(conversation, userA));
		participantRepository.save(new ConversationParticipant(conversation, userB));
		return conversation;
	}

	private ConversationResponse toResponse(Conversation conversation, Long currentUserId) {
		List<ConversationParticipant> participants = participantRepository.findByConversationId(conversation.getId());
		List<UserResponse> participantResponses = participants.stream()
				.map(p -> UserResponse.from(p.getUser()))
				.toList();

		MessageResponse lastMessage = messageRepository.findLastMessage(conversation.getId())
				.map(MessageResponse::from)
				.orElse(null);

		long unreadCount = 0;
		ConversationParticipant currentParticipant = participants.stream()
				.filter(p -> p.getUser().getId().equals(currentUserId))
				.findFirst()
				.orElse(null);

		if (currentParticipant != null && lastMessage != null) {
			Long lastRead = currentParticipant.getLastReadMessageId();
			if (lastRead == null) {
				unreadCount = messageRepository.countByConversationIdAndIdGreaterThan(conversation.getId(), 0L);
			}
			else {
				unreadCount = messageRepository.countByConversationIdAndIdGreaterThan(conversation.getId(), lastRead);
			}
		}

		String displayName = conversation.getName();
		if (conversation.getType() == ConversationType.DIRECT) {
			displayName = participants.stream()
					.map(p -> p.getUser())
					.filter(u -> !u.getId().equals(currentUserId))
					.map(u -> u.getFirstName() + " " + u.getLastName())
					.findFirst()
					.orElse("Direct Chat");
		}

		return new ConversationResponse(
				conversation.getId(),
				conversation.getType(),
				displayName,
				participantResponses,
				lastMessage,
				unreadCount,
				conversation.getCreatedAt()
		);
	}
}
