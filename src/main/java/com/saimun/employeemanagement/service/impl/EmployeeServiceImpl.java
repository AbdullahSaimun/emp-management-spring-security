package com.saimun.employeemanagement.service.impl;

import com.saimun.employeemanagement.common.ApiResponse;
import com.saimun.employeemanagement.dto.EmpListResponseDTO;
import com.saimun.employeemanagement.exception.DepartmentAccessDeniedException;
import com.saimun.employeemanagement.model.Employee;
import com.saimun.employeemanagement.repo.EmployeeRepository;
import com.saimun.employeemanagement.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

	private final EmployeeRepository employeeRepository;

	@Override
	public Employee createEmployee(Employee employee, Long loggedIndDeptId) {
		if (!employee.getDepartment().getId().equals(loggedIndDeptId)) {
			throw new DepartmentAccessDeniedException("Cannot create employee for another department");
		}
		if(employeeRepository.existsByEmail(employee.getEmail())) {
			throw new IllegalArgumentException("Email already exists");
		}

//		salary validation; must be more than 0
		if (employee.getSalary() <=  0) {
			throw new IllegalArgumentException("Salary must be more than 0");
		}
		return employeeRepository.save(employee);
	}

	@Override
	public Employee updateEmployee(Long employeeId, Employee employee, Long loggedInDeptId) {
		Employee existing = employeeRepository
				.findById(employeeId)
				.orElseThrow(() -> new IllegalArgumentException("Employee not found"));
		if (!existing.getDepartment().getId().equals(loggedInDeptId)) {
			throw new DepartmentAccessDeniedException("Cannot update employee for another department");
		}
		existing.setName(employee.getName());
		existing.setEmail(employee.getEmail());
		existing.setSalary(employee.getSalary());
		return employeeRepository.save(existing);
	}

	@Override
	public ResponseEntity<ApiResponse<List<EmpListResponseDTO>>> getEmployeesByDepartmentId(Long departmentId) {
		var employees = employeeRepository.findByDepartmentId(departmentId);
		var employeesfinalList = employees.stream().map(obj -> {
			return EmpListResponseDTO.builder().
					empId(obj.getId()).
					empName(obj.getName()).
					deptName(obj.getDepartment().getName()).
					build();
		}).collect(Collectors.toList());
		return ResponseEntity.ok(ApiResponse.success("Employees fetched successfully", employeesfinalList));
	}

	@Override
	@Transactional(readOnly = true)
	public Employee getEmployeeById(Long employeeId, Long departmentId) {
		return employeeRepository
				.findByIdAndDepartmentId(employeeId, departmentId)
				 .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
	}
}
