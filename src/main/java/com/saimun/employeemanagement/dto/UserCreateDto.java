package com.saimun.employeemanagement.dto;

import lombok.Data;

import java.util.Set;

@Data
public class UserCreateDto {
	private String username;
	private String password;
	private Long departmentId;
	private Set<String> roles;
}
