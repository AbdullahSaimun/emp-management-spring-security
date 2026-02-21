package com.saimun.employeemanagement.exception;

public class DepartmentAccessDeniedException extends RuntimeException{
	public DepartmentAccessDeniedException(String message) {
		super(message);
	}
}
