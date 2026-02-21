package com.saimun.employeemanagement.service.impl;

import com.saimun.employeemanagement.dto.UserCreateDto;
import com.saimun.employeemanagement.model.Department;
import com.saimun.employeemanagement.model.Role;
import com.saimun.employeemanagement.model.User;
import com.saimun.employeemanagement.repo.DepartmentRepository;
import com.saimun.employeemanagement.repo.RoleRepository;
import com.saimun.employeemanagement.repo.UserRepository;
import com.saimun.employeemanagement.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final DepartmentRepository departmentRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;

	public UserServiceImpl(UserRepository userRepository, DepartmentRepository departmentRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.departmentRepository = departmentRepository;
		this.roleRepository = roleRepository;
		this.passwordEncoder = passwordEncoder;
	}
	@Override
	public User createUser(UserCreateDto request) {
		Department department = departmentRepository.findById(request.getDepartmentId())
				.orElseThrow(() -> new RuntimeException("Department not found"));

		Set<Role> roles = request.getRoles().stream()
				.map(roleName -> roleRepository.findByName(roleName)
						.orElseThrow(() -> new RuntimeException("Role not found: " + roleName)))
				.collect(Collectors.toSet());

		User user = User.builder()
				.username(request.getUsername())
				.password(passwordEncoder.encode(request.getPassword())) // 🔥 FIX
				.department(department)
				.roles(roles)
				.build();

		return userRepository.save(user);
	}
}
