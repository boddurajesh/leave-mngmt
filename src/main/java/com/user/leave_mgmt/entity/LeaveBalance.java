package com.user.leave_mgmt.entity;

import com.user.leave_mgmt.enums.LeaveType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "leave_balances",
        uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id","year","type"}))
@Data
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
public class LeaveBalance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="employee_id", nullable=false)
    private Employee employee;

    private Integer year;

    @Enumerated(EnumType.STRING)
    private LeaveType type;

    private Integer totalAllocated;

    private Integer used = 0;

    public Integer getRemaining() {
        return totalAllocated - (used == null ? 0 : used);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public LeaveType getType() {
        return type;
    }

    public void setType(LeaveType type) {
        this.type = type;
    }

    public Integer getTotalAllocated() {
        return totalAllocated;
    }

    public void setTotalAllocated(Integer totalAllocated) {
        this.totalAllocated = totalAllocated;
    }

    public Integer getUsed() {
        return used;
    }

    public void setUsed(Integer used) {
        this.used = used;
    }

    public LeaveBalance(Long id, Employee employee, Integer year, LeaveType type, Integer totalAllocated, Integer used) {
        this.id = id;
        this.employee = employee;
        this.year = year;
        this.type = type;
        this.totalAllocated = totalAllocated;
        this.used = used;
    }

    public LeaveBalance() {
    }
}
