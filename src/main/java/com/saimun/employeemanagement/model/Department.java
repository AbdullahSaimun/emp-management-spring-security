package com.saimun.employeemanagement.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name="departments")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Department {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String name;

	@OneToMany(mappedBy = "department",
			cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private Set<User> users;

	@OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
	private Set<Employee> employees;
}
