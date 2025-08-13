package com.user.leave_mgmt.repository;

import com.user.leave_mgmt.entity.LeaveBalance;
import com.user.leave_mgmt.enums.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {
    Optional<LeaveBalance> findByEmployeeIdAndYearAndType(Long empId, Integer year, LeaveType type);
    List<LeaveBalance> findByEmployeeIdAndYear(Long empId, Integer year);
}
