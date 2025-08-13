package com.user.leave_mgmt.services;

import com.user.leave_mgmt.dto.EmployeeCreateDto;
import com.user.leave_mgmt.entity.Employee;
import com.user.leave_mgmt.entity.LeaveBalance;
import com.user.leave_mgmt.enums.LeaveType;
import com.user.leave_mgmt.enums.Role;
import com.user.leave_mgmt.repository.EmployeeRepository;
import com.user.leave_mgmt.repository.LeaveBalanceRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
//@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final LeaveBalanceRepository balanceRepo;
    private final PasswordEncoder passwordEncoder;

    // Default allocations - can be changed as needed
    private static final int DEFAULT_PAID = 18;
    private static final int DEFAULT_SICK = 10;

    public EmployeeService(EmployeeRepository employeeRepository, LeaveBalanceRepository balanceRepo, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.balanceRepo = balanceRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Employee createEmployee(EmployeeCreateDto dto) {
        // Check if email already exists
        if (employeeRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        // Create new employee without Lombok builder
        Employee e = new Employee();
        e.setName(dto.getName());
        e.setEmail(dto.getEmail());
        e.setDepartment(dto.getDepartment());
        e.setJoiningDate(dto.getJoiningDate());

        // Encode password before saving
        e.setPassword(passwordEncoder.encode(dto.getPassword()));

        // Set role (from DTO or default)
        e.setRole(dto.getRole() != null ? dto.getRole() : Role.EMPLOYEE);

        // Save employee
        e = employeeRepository.save(e);

        int year = e.getJoiningDate().getYear();

        // Create PAID leave balance
        LeaveBalance paid = new LeaveBalance();
        paid.setEmployee(e);
        paid.setYear(year);
        paid.setType(LeaveType.PAID);
        paid.setTotalAllocated(DEFAULT_PAID);
        paid.setUsed(0);

        // Create SICK leave balance
        LeaveBalance sick = new LeaveBalance();
        sick.setEmployee(e);
        sick.setYear(year);
        sick.setType(LeaveType.SICK);
        sick.setTotalAllocated(DEFAULT_SICK);
        sick.setUsed(0);

        // Save leave balances
        balanceRepo.saveAll(List.of(paid, sick));

        return e;
    }

    public Employee findById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
    }
}

