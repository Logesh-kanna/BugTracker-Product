package com.project.BugTracker.config.jwt;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.project.BugTracker.config.service.UserDetailImpl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.impl.lang.Function;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private String secretKey = "ejYoCz4nIUkLjeIibmE9UGSH8Vi2bu54qUNnc88kBgVHQvqXwNzGMSvCVFfdcYSq";

	public String generateToken(Authentication authentication) {
		System.out.println(secretKey);
		UserDetailImpl userDetails = (UserDetailImpl) authentication.getPrincipal();
		Map<String, Object> claims = new HashMap<>();
		return createToken(claims, userDetails.getUsername());
	}

	public String createToken(Map<String, Object> claims, String email) {
		return Jwts.builder().claims(claims).subject(email).issuedAt(new Date(System.currentTimeMillis()))
				.expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24)).signWith(getKeys()).compact();
	}

	public SecretKey getKeys() {
		byte[] key = Decoders.BASE64.decode(secretKey);
		return Keys.hmacShaKeyFor(key);
	}

	public Claims extractAllClaims(String token) {
		byte[] skey = Decoders.BASE64.decode(secretKey);
		SecretKey key = Keys.hmacShaKeyFor(skey);
		return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
	}

	public <T> T extractClaims(String token, Function<Claims, T> ClaimsResolver) {
		Claims claims = extractAllClaims(token);
		return ClaimsResolver.apply(claims);
	}

	public String extractUsername(String token) {
		return extractClaims(token, Claims::getSubject);
	}

	public Date extractExpiration(String token) {
		return extractClaims(token, Claims::getExpiration);
	}

	public Boolean isTokenValid(String token) {
		return extractExpiration(token).before(new Date());
	}

	public Boolean validToken(String token, String email) {
		String username = extractUsername(token);
		return (username.equals(email)) && !isTokenValid(token);
	}

}
