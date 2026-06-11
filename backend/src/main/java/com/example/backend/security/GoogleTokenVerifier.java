package com.example.backend.security;

import com.example.backend.config.GoogleOAuthProperties;
import com.example.backend.exception.InvalidCredentialsException;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import java.util.Collections;
import org.springframework.stereotype.Component;

@Component
public class GoogleTokenVerifier {

	private final GoogleIdTokenVerifier verifier;

	public GoogleTokenVerifier(GoogleOAuthProperties properties) {
		this.verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
				.setAudience(Collections.singletonList(properties.clientId()))
				.build();
	}

	public GoogleUserInfo verify(String idToken) {
		try {
			GoogleIdToken token = verifier.verify(idToken);
			if (token == null) {
				throw new InvalidCredentialsException();
			}
			GoogleIdToken.Payload payload = token.getPayload();
			return new GoogleUserInfo(
					payload.getSubject(),
					payload.getEmail(),
					(String) payload.get("given_name"),
					(String) payload.get("family_name"),
					(String) payload.get("picture")
			);
		}
		catch (InvalidCredentialsException ex) {
			throw ex;
		}
		catch (Exception ex) {
			throw new InvalidCredentialsException();
		}
	}

	public record GoogleUserInfo(
			String subject,
			String email,
			String givenName,
			String familyName,
			String picture
	) {
	}
}
