package com.user.leave_mgmt.dto;

import com.user.leave_mgmt.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class EmployeeCreateDto {
    @NotBlank
    private String name;
    @Email
    @NotBlank private String email;
    private String department;
    @NotNull
    private LocalDate joiningDate;

    @NotBlank
    private String password; // BCrypt encoded


    private Role role = Role.EMPLOYEE;

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    public EmployeeCreateDto(String name, String email, String department, LocalDate joiningDate) {
        this.name = name;
        this.email = email;
        this.department = department;
        this.joiningDate = joiningDate;
    }

    public EmployeeCreateDto(String name, String email, String department, LocalDate joiningDate, String password, Role role) {
        this.name = name;
        this.email = email;
        this.department = department;
        this.joiningDate = joiningDate;
        this.password = password;
        this.role = role;
    }

    public EmployeeCreateDto() {
    }
}
