package com.saimun.employeemanagement.datainitializer;

import com.saimun.employeemanagement.model.Department;
import com.saimun.employeemanagement.model.Role;
import com.saimun.employeemanagement.model.User;
import com.saimun.employeemanagement.repo.DepartmentRepository;
import com.saimun.employeemanagement.repo.RoleRepository;
import com.saimun.employeemanagement.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {
	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final DepartmentRepository departmentRepository;
	private final PasswordEncoder passwordEncoder;

	@Bean
	public CommandLineRunner initUsers() {
		return args -> {

			// 1️⃣ Create department if not exists
			Department department = departmentRepository.findById(1L)
					.orElseGet(() -> departmentRepository.save(
							Department.builder()
									.name("IT")
									.build()
					));

			// 2️⃣ Create role if not exists
			Role adminRole = roleRepository.findByName("ADMIN")
					.orElseGet(() -> roleRepository.save(
							Role.builder()
									.name("ADMIN")
									.build()
					));

			// 3️⃣ Create user if not exists
			if (userRepository.findByUsername("saimun").isEmpty()) {

				User admin = User.builder()
						.username("saimun")
						.password(passwordEncoder.encode("salman")) // 🔥 BCrypt
						.department(department)
						.roles(Set.of(adminRole))
						.build();

				userRepository.save(admin);

				System.out.println("✅ Default admin user created");
			} else {
				System.out.println("ℹ️ Admin user already exists");
			}
		};
	}
}
