package com.saimun.employeemanagement.controller;

import com.saimun.employeemanagement.common.ApiResponse;
import com.saimun.employeemanagement.dto.EmpListResponseDTO;
import com.saimun.employeemanagement.model.Employee;
import com.saimun.employeemanagement.service.EmployeeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/emp")
public class EmployeeController {
	private final EmployeeService employeeService;
	public EmployeeController(EmployeeService employeeService) {
		this.employeeService = employeeService;
	}

	@RequestMapping("/all")
	public ResponseEntity<ApiResponse<List<EmpListResponseDTO>>> getEmployeesByDepartmentId(@RequestParam("id") Long id) {
		return  employeeService.getEmployeesByDepartmentId(id);

	}

}
