package com.awards.golden.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.awards.golden.security.LoginRequest;
import com.awards.golden.security.TokenResponse;
import com.awards.golden.security.TokenService;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final TokenService tokenService;
	private final long expirySeconds;

	public AuthController(AuthenticationManager authenticationManager, TokenService tokenService,
			@Value("${security.jwt.expiry-seconds:3600}") long expirySeconds) {
		this.authenticationManager = authenticationManager;
		this.tokenService = tokenService;
		this.expirySeconds = expirySeconds;
	}

	@PostMapping("/login")
	public TokenResponse login(@RequestBody LoginRequest request) {
		// Throws AuthenticationException (-> 401) when credentials are invalid.
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.username(), request.password()));

		String token = tokenService.generateToken(authentication);
		return TokenResponse.bearer(token, expirySeconds);
	}

}
