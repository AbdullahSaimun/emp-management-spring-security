package com.saimun.employeemanagement.controller;

import com.saimun.employeemanagement.common.ApiResponse;
import com.saimun.employeemanagement.dto.LoginRequest;
import com.saimun.employeemanagement.model.RefreshToken;
import com.saimun.employeemanagement.model.Role;
import com.saimun.employeemanagement.model.User;
import com.saimun.employeemanagement.repo.UserRepository;
import com.saimun.employeemanagement.security.JwtUtil;
import com.saimun.employeemanagement.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
	private final UserRepository userRepository;
	private final AuthenticationManager authenticationManager;
	private final RefreshTokenService refreshTokenService;

	@PostMapping("/login")
	public ResponseEntity<ApiResponse<Map<String, String>>> login(@RequestBody LoginRequest request) {

		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(
						request.getUsername(),
						request.getPassword()
				)
		);

		User user = userRepository.findByUsername(request.getUsername()).orElseThrow();

		Map<String, Object> claims = new HashMap<>();
		claims.put("roles", user.getRoles().stream().map(Role::getName).toList());
		claims.put("departmentId", user.getDepartment().getId());

		String token = JwtUtil.generateToken(user.getUsername(), claims);
		RefreshToken refreshToken = refreshTokenService
				.createRefreshToken(user.getUsername());


		return ResponseEntity.ok(
				ApiResponse.success("Login successful",
						Map.of(
								"accessToken", token,
								"refreshToken", refreshToken.getToken()
						))
		);
	}

	@PostMapping("/refresh")
	public ResponseEntity<?> refresh(@RequestBody Map<String, String> request) {

		String requestRefreshToken = request.get("refreshToken");

		RefreshToken refreshToken =
				refreshTokenService.verifyRefreshToken(requestRefreshToken);

		User user = refreshToken.getUser();

		Map<String, Object> claims = new HashMap<>();
		claims.put("roles", user.getRoles()
				.stream().map(Role::getName).toList());
		claims.put("departmentId", user.getDepartment().getId());

		String newAccessToken =
				JwtUtil.generateToken(user.getUsername(), claims);

		return ResponseEntity.ok(
				Map.of("accessToken", newAccessToken)
		);
	}

	@PostMapping("/logout")
	public ResponseEntity<?> logout(@RequestBody Map<String, String> request) {

		String refreshToken = request.get("refreshToken");

		refreshTokenService.revokeToken(refreshToken);

		return ResponseEntity.ok("Logged out successfully");
	}
}
