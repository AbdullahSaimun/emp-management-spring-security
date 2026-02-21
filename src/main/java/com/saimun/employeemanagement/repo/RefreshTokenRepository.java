package com.saimun.employeemanagement.repo;

import com.saimun.employeemanagement.model.RefreshToken;
import com.saimun.employeemanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
	Optional<RefreshToken> findByToken(String token);
	void deleteByUser(User user);
}