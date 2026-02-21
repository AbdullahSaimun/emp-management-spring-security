package com.saimun.employeemanagement.service;

import com.saimun.employeemanagement.model.RefreshToken;
import com.saimun.employeemanagement.model.User;
import com.saimun.employeemanagement.repo.RefreshTokenRepository;
import com.saimun.employeemanagement.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

	private final RefreshTokenRepository repository;
	private final UserRepository userRepository;

	private static final long REFRESH_EXPIRATION =
			1000L * 60 * 60 * 24 * 7; // 7 days

	public RefreshToken createRefreshToken(String username) {
		User user = userRepository.findByUsername(username)
				.orElseThrow();

		RefreshToken token = RefreshToken.builder()
				.user(user)
				.token(UUID.randomUUID().toString())
				.expiryDate(new Date(System.currentTimeMillis() + REFRESH_EXPIRATION))
				.revoked(false)
				.build();

		return repository.save(token);
	}

	public RefreshToken verifyRefreshToken(String token) {
		RefreshToken refreshToken = repository.findByToken(token)
				.orElseThrow(() -> new RuntimeException("Invalid refresh token"));

		if (refreshToken.isRevoked() ||
				refreshToken.getExpiryDate().before(new Date())) {
			throw new RuntimeException("Refresh token expired");
		}

		return refreshToken;
	}

	public void revokeToken(String token) {
		repository.findByToken(token).ifPresent(rt -> {
			rt.setRevoked(true);
			repository.save(rt);
		});
	}

	public void revokeAllUserTokens(User user) {
		repository.deleteByUser(user);
	}
}
