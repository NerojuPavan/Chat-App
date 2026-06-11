package com.example.backend.chat.controller;

import com.example.backend.chat.dto.ConversationResponse;
import com.example.backend.chat.dto.CreateDirectRequest;
import com.example.backend.chat.dto.CreateGroupRequest;
import com.example.backend.chat.dto.MarkReadRequest;
import com.example.backend.chat.dto.MessageResponse;
import com.example.backend.chat.dto.PresenceResponse;
import com.example.backend.chat.dto.SendMessageRequest;
import com.example.backend.chat.service.ConversationService;
import com.example.backend.chat.service.MessageService;
import com.example.backend.chat.service.PresenceService;
import com.example.backend.chat.service.ReadReceiptService;
import com.example.backend.dto.UserResponse;
import com.example.backend.entity.User;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.AuthService;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

	private final AuthService authService;
	private final ConversationService conversationService;
	private final MessageService messageService;
	private final ReadReceiptService readReceiptService;
	private final PresenceService presenceService;
	private final UserRepository userRepository;

	public ChatController(
			AuthService authService,
			ConversationService conversationService,
			MessageService messageService,
			ReadReceiptService readReceiptService,
			PresenceService presenceService,
			UserRepository userRepository
	) {
		this.authService = authService;
		this.conversationService = conversationService;
		this.messageService = messageService;
		this.readReceiptService = readReceiptService;
		this.presenceService = presenceService;
		this.userRepository = userRepository;
	}

	@GetMapping("/conversations")
	public List<ConversationResponse> listConversations() {
		return conversationService.listConversations(authService.getCurrentUserEntity());
	}

	@PostMapping("/conversations/direct")
	@ResponseStatus(HttpStatus.CREATED)
	public ConversationResponse createDirect(@Valid @RequestBody CreateDirectRequest request) {
		return conversationService.findOrCreateDirect(authService.getCurrentUserEntity(), request.userId());
	}

	@PostMapping("/conversations/group")
	@ResponseStatus(HttpStatus.CREATED)
	public ConversationResponse createGroup(@Valid @RequestBody CreateGroupRequest request) {
		return conversationService.createGroup(authService.getCurrentUserEntity(), request);
	}

	@GetMapping("/conversations/{id}/messages")
	public List<MessageResponse> getMessages(
			@PathVariable Long id,
			@RequestParam(required = false) Long before,
			@RequestParam(defaultValue = "50") int limit
	) {
		return messageService.getMessages(authService.getCurrentUserEntity(), id, before, limit);
	}

	@PostMapping("/conversations/{id}/messages")
	@ResponseStatus(HttpStatus.CREATED)
	public MessageResponse sendMessage(@PathVariable Long id, @Valid @RequestBody SendMessageRequest request) {
		return messageService.sendMessage(authService.getCurrentUserEntity(), id, request);
	}

	@PostMapping("/conversations/{id}/read")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void markRead(@PathVariable Long id, @Valid @RequestBody MarkReadRequest request) {
		readReceiptService.markRead(authService.getCurrentUserEntity(), id, request);
	}

	@GetMapping("/users/search")
	public List<UserResponse> searchUsers(@RequestParam String q) {
		User currentUser = authService.getCurrentUserEntity();
		String query = q.toLowerCase();
		return userRepository.findAll().stream()
				.filter(u -> !u.getId().equals(currentUser.getId()))
				.filter(u -> u.getEmail().toLowerCase().contains(query)
						|| u.getFirstName().toLowerCase().contains(query)
						|| u.getLastName().toLowerCase().contains(query))
				.limit(20)
				.map(UserResponse::from)
				.toList();
	}

	@GetMapping("/presence")
	public PresenceResponse getPresence(@RequestParam String userIds) {
		List<Long> ids = Arrays.stream(userIds.split(","))
				.filter(s -> !s.isBlank())
				.map(Long::parseLong)
				.toList();
		return new PresenceResponse(presenceService.getPresence(ids));
	}
}
