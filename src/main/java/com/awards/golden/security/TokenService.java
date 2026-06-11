package com.awards.golden.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

	private final JwtEncoder jwtEncoder;
	private final long expirySeconds;

	public TokenService(JwtEncoder jwtEncoder,
			@Value("${security.jwt.expiry-seconds:3600}") long expirySeconds) {
		this.jwtEncoder = jwtEncoder;
		this.expirySeconds = expirySeconds;
	}

	/**
	 * Builds a signed JWT for an authenticated user. The granted authorities are
	 * stored, without their {@code ROLE_} prefix, in a custom {@code roles} claim
	 * that {@code SecurityConfig} reads back on incoming requests.
	 */
	public String generateToken(Authentication authentication) {
		Instant now = Instant.now();

		String roles = authentication.getAuthorities().stream()
			.map(GrantedAuthority::getAuthority)
			.map(authority -> authority.startsWith("ROLE_") ? authority.substring("ROLE_".length()) : authority)
			.collect(Collectors.joining(" "));

		JwtClaimsSet claims = JwtClaimsSet.builder()
			.issuer("golden-awards")
			.issuedAt(now)
			.expiresAt(now.plus(expirySeconds, ChronoUnit.SECONDS))
			.subject(authentication.getName())
			.claim("roles", roles)
			.build();

		// The encoder defaults to RS256; force HS256 to match the HMAC secret key.
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

}
