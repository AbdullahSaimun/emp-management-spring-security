package com.saimun.employeemanagement.service;


import com.saimun.employeemanagement.common.ApiResponse;
import com.saimun.employeemanagement.dto.EmpListResponseDTO;
import com.saimun.employeemanagement.model.Employee;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface EmployeeService {
	Employee createEmployee(Employee employee, Long loggedIndDeptId);

	Employee updateEmployee(Long employeeId, Employee employee, Long loggedInDeptId);

	ResponseEntity<ApiResponse<List<EmpListResponseDTO>>> getEmployeesByDepartmentId(Long departmentId);

	Employee getEmployeeById(Long employeeId, Long departmentId);
}
