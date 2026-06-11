package com.example.backend.service;

import com.example.backend.dto.AuthResponse;
import com.example.backend.dto.LoginRequest;
import com.example.backend.dto.RegisterRequest;
import com.example.backend.dto.UserResponse;
import com.example.backend.entity.AuthProvider;
import com.example.backend.entity.User;
import com.example.backend.exception.DuplicateEmailException;
import com.example.backend.exception.InvalidCredentialsException;
import com.example.backend.exception.InvalidRefreshTokenException;
import com.example.backend.repository.UserRepository;
import com.example.backend.security.GoogleTokenVerifier;
import com.example.backend.security.JwtService;
import com.example.backend.security.RefreshTokenService;
import com.example.backend.security.UserPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final RefreshTokenService refreshTokenService;
	private final GoogleTokenVerifier googleTokenVerifier;

	public AuthService(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			JwtService jwtService,
			RefreshTokenService refreshTokenService,
			GoogleTokenVerifier googleTokenVerifier
	) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.refreshTokenService = refreshTokenService;
		this.googleTokenVerifier = googleTokenVerifier;
	}

	@Transactional
	public AuthResponse register(RegisterRequest request) {
		if (userRepository.existsByEmail(request.email())) {
			throw new DuplicateEmailException(request.email());
		}

		User user = new User(
				request.email(),
				passwordEncoder.encode(request.password()),
				request.firstName(),
				request.lastName()
		);
		userRepository.save(user);
		return buildAuthResponse(user);
	}

	public AuthResponse login(LoginRequest request) {
		User user = userRepository.findByEmail(request.email())
				.orElseThrow(InvalidCredentialsException::new);

		if (user.getPassword() == null) {
			throw new InvalidCredentialsException();
		}

		if (!passwordEncoder.matches(request.password(), user.getPassword())) {
			throw new InvalidCredentialsException();
		}

		return buildAuthResponse(user);
	}

	@Transactional
	public AuthResponse googleLogin(String idToken) {
		GoogleTokenVerifier.GoogleUserInfo googleUser = googleTokenVerifier.verify(idToken);

		User user = userRepository.findByAuthProviderAndProviderId(AuthProvider.GOOGLE, googleUser.subject())
				.orElseGet(() -> userRepository.findByEmail(googleUser.email())
						.map(existing -> linkGoogleAccount(existing, googleUser))
						.orElseGet(() -> createGoogleUser(googleUser)));

		return buildAuthResponse(user);
	}

	public AuthResponse refresh(String refreshToken) {
		Long userId = refreshTokenService.validateAndGetUserId(refreshToken);
		if (userId == null) {
			throw new InvalidRefreshTokenException();
		}

		User user = userRepository.findById(userId)
				.orElseThrow(InvalidRefreshTokenException::new);

		String accessToken = jwtService.generateAccessToken(user);
		return new AuthResponse(accessToken, refreshToken, UserResponse.from(user));
	}

	public UserResponse getCurrentUser() {
		UserPrincipal principal = (UserPrincipal) SecurityContextHolder.getContext()
				.getAuthentication()
				.getPrincipal();
		return UserResponse.from(principal.getUser());
	}

	public void logout(String refreshToken) {
		if (refreshToken != null && !refreshToken.isBlank()) {
			refreshTokenService.revokeRefreshToken(refreshToken);
		}
	}

	public User getCurrentUserEntity() {
		UserPrincipal principal = (UserPrincipal) SecurityContextHolder.getContext()
				.getAuthentication()
				.getPrincipal();
		return principal.getUser();
	}

	private User linkGoogleAccount(User user, GoogleTokenVerifier.GoogleUserInfo googleUser) {
		user.setAuthProvider(AuthProvider.GOOGLE);
		user.setProviderId(googleUser.subject());
		if (googleUser.picture() != null) {
			user.setAvatarUrl(googleUser.picture());
		}
		return userRepository.save(user);
	}

	private User createGoogleUser(GoogleTokenVerifier.GoogleUserInfo googleUser) {
		User user = new User(
				googleUser.email(),
				null,
				googleUser.givenName() != null ? googleUser.givenName() : "User",
				googleUser.familyName() != null ? googleUser.familyName() : ""
		);
		user.setAuthProvider(AuthProvider.GOOGLE);
		user.setProviderId(googleUser.subject());
		user.setAvatarUrl(googleUser.picture());
		return userRepository.save(user);
	}

	private AuthResponse buildAuthResponse(User user) {
		String accessToken = jwtService.generateAccessToken(user);
		String refreshToken = refreshTokenService.createRefreshToken(user.getId());
		return new AuthResponse(accessToken, refreshToken, UserResponse.from(user));
	}
}
