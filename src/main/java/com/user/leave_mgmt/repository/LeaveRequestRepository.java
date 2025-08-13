package com.user.leave_mgmt.repository;

import com.user.leave_mgmt.entity.LeaveRequest;
import com.user.leave_mgmt.enums.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee.id = :empId AND lr.status IN :statuses")
    List<LeaveRequest> findByEmployeeIdAndStatuses(@Param("empId") Long empId, @Param("statuses") List<LeaveStatus> statuses);

    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee.id = :empId "
            + "AND NOT (lr.endDate < :start OR lr.startDate > :end) "
            + "AND lr.status IN :statuses")
    List<LeaveRequest> findOverlapping(@Param("empId") Long empId,
                                       @Param("start") LocalDate start,
                                       @Param("end") LocalDate end,
                                       @Param("statuses") List<LeaveStatus> statuses);
}