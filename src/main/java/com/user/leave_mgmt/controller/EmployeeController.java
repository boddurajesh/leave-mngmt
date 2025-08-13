package com.user.leave_mgmt.controller;

import com.user.leave_mgmt.dto.EmployeeCreateDto;
import com.user.leave_mgmt.entity.Employee;
import com.user.leave_mgmt.services.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/employees")

public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }


    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Employee> create(@Valid @RequestBody EmployeeCreateDto dto) {
        Employee e = employeeService.createEmployee(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(e);
    }

    @GetMapping("/{id}")
    public Employee get(@PathVariable Long id) {
        return employeeService.findById(id);
    }
}
