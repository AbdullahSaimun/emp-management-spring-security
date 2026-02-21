package com.saimun.employeemanagement.service;

import com.saimun.employeemanagement.dto.UserCreateDto;
import com.saimun.employeemanagement.model.User;

public interface UserService {
	User createUser(UserCreateDto user);


}
