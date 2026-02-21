package com.saimun.employeemanagement.security;

import java.security.Key;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;


public class JwtUtil {
	private static final Key KEY =
			Keys.hmacShaKeyFor("my-super-secret-key-my-super-secret-key".getBytes());

//	private static final long EXPIRATION = 1000 * 60 * 60; // 1 hour
	private static final long ACCESS_EXPIRATION = 1000 * 60 * 15; // 15 minutes
	private static final long REFRESH_EXPIRATION = 1000L * 60 * 60 * 24 * 7; // 7 days

	public static String generateToken(String username, Map<String, Object> claims) {
		return Jwts.builder()
				.setSubject(username)
				.addClaims(claims)
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + ACCESS_EXPIRATION))
				.signWith(KEY, SignatureAlgorithm.HS256)
				.compact();
	}

	public static Claims extractClaims(String token) {
		return Jwts.parserBuilder()
				.setSigningKey(KEY)
				.build()
				.parseClaimsJws(token)
				.getBody();
	}

	public static String extractUsername(String token) {
		return extractClaims(token).getSubject();
	}


	public static Collection<? extends GrantedAuthority> extractAuthorities(Claims claims) {

		Object rolesObj = claims.get("roles");

		if (!(rolesObj instanceof List<?> roles)) {
			return List.of();
		}

		return roles.stream()
				.map(String::valueOf)   // SAFE conversion
				.map(role -> role.startsWith("ROLE_")
						? role
						: "ROLE_" + role)
				.map(SimpleGrantedAuthority::new)
				.collect(Collectors.toList());
	}
}
