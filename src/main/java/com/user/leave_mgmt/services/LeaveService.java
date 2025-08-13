package com.user.leave_mgmt.services;

import com.user.leave_mgmt.dto.LeaveApplyDto;
import com.user.leave_mgmt.entity.Employee;
import com.user.leave_mgmt.entity.LeaveBalance;
import com.user.leave_mgmt.entity.LeaveRequest;
import com.user.leave_mgmt.enums.LeaveStatus;
import com.user.leave_mgmt.enums.LeaveType;
import com.user.leave_mgmt.repository.EmployeeRepository;
import com.user.leave_mgmt.repository.LeaveBalanceRepository;
import com.user.leave_mgmt.repository.LeaveRequestRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
//@RequiredArgsConstructor
public class LeaveService {
    private final EmployeeService employeeService;
    private final LeaveRequestRepository leaveRepo;
    private final LeaveBalanceRepository balanceRepo;
    private final EmployeeRepository employeeRepo;

    private static final List<LeaveStatus> OVERLAP_STATUSES =
            List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED);

    public LeaveService(EmployeeService employeeService,
                               LeaveRequestRepository leaveRepo,
                               LeaveBalanceRepository balanceRepo,
                               EmployeeRepository employeeRepo) {
        this.employeeService = employeeService;
        this.leaveRepo = leaveRepo;
        this.balanceRepo = balanceRepo;
        this.employeeRepo = employeeRepo;
    }

    @Transactional
    public LeaveRequest applyLeave(Long employeeId, LeaveApplyDto dto) {
        Employee e = employeeService.findById(employeeId);

        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date before start date");
        }
        if (dto.getStartDate().isBefore(e.getJoiningDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot apply leave before joining date");
        }

        long days = ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1;
        if (days <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid leave duration");
        }

        // Check overlapping leaves
        List<LeaveRequest> overlaps = leaveRepo.findOverlapping(employeeId, dto.getStartDate(), dto.getEndDate(), OVERLAP_STATUSES);
        if (!overlaps.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Overlapping leave exists");
        }

        // Check leave balance
        if (dto.getType() != LeaveType.UNPAID) {
            Map<Integer, Long> daysPerYear = splitDaysPerYear(dto.getStartDate(), dto.getEndDate());
            for (Map.Entry<Integer, Long> ent : daysPerYear.entrySet()) {
                Integer year = ent.getKey();
                int requested = ent.getValue().intValue();
                LeaveBalance bal = balanceRepo.findByEmployeeIdAndYearAndType(employeeId, year, dto.getType())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "No balance found for year " + year + " and type " + dto.getType()));
                if (bal.getRemaining() < requested) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance for year " + year);
                }
            }
        }

        // Create LeaveRequest without builder
        LeaveRequest lr = new LeaveRequest();
        lr.setEmployee(e);
        lr.setStartDate(dto.getStartDate());
        lr.setEndDate(dto.getEndDate());
        lr.setDaysRequested((int) days);
        lr.setType(dto.getType());
        lr.setStatus(LeaveStatus.PENDING);
        lr.setReason(dto.getReason());


        return leaveRepo.save(lr);
    }

    private Map<Integer, Long> splitDaysPerYear(LocalDate start, LocalDate end) {
        Map<Integer, Long> map = new HashMap<>();
        LocalDate cur = start;
        while (!cur.isAfter(end)) {
            int y = cur.getYear();
            LocalDate yearEnd = LocalDate.of(y, 12, 31);
            LocalDate segEnd = end.isBefore(yearEnd) ? end : yearEnd;
            long cnt = ChronoUnit.DAYS.between(cur, segEnd) + 1;
            map.merge(y, cnt, Long::sum);
            cur = segEnd.plusDays(1);
        }
        return map;
    }

    @Transactional
    public LeaveRequest approveLeave(Long leaveId, String approver) {
        LeaveRequest lr = leaveRepo.findById(leaveId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Leave request not found"));
        if (lr.getStatus() != LeaveStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only pending leave can be approved");
        }

        // Deduct balances if applicable
        if (lr.getType() != LeaveType.UNPAID) {
            Map<Integer, Long> daysPerYear = splitDaysPerYear(lr.getStartDate(), lr.getEndDate());
            for (Map.Entry<Integer, Long> ent : daysPerYear.entrySet()) {
                Integer year = ent.getKey();
                int days = ent.getValue().intValue();
                LeaveBalance bal = balanceRepo.findByEmployeeIdAndYearAndType(lr.getEmployee().getId(), year, lr.getType())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Balance missing for year " + year));
                if (bal.getRemaining() < days) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance during approval for year " + year);
                }
                bal.setUsed(bal.getUsed() + days);
                balanceRepo.save(bal);
            }
        }

        lr.setStatus(LeaveStatus.APPROVED);
        lr.setReviewedBy(approver);
        lr.setReviewedAt(Instant.now());

        Hibernate.initialize(lr.getEmployee());
        return leaveRepo.save(lr);
    }

    @Transactional
    public LeaveRequest rejectLeave(Long leaveId, String approver, String reason) {
        LeaveRequest lr = leaveRepo.findById(leaveId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Leave request not found"));
        if (lr.getStatus() != LeaveStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only pending leave can be rejected");
        }
        lr.setStatus(LeaveStatus.REJECTED);
        lr.setReviewedBy(approver);
        lr.setReviewedAt(Instant.now());
        lr.setRejectionReason(reason);
        return leaveRepo.save(lr);
    }

    public List<LeaveBalance> getBalances(Long employeeId, Integer year) {
        if (year == null) {
            year = LocalDate.now().getYear();
        }
        employeeService.findById(employeeId); // validate exists
        return balanceRepo.findByEmployeeIdAndYear(employeeId, year);
    }

    public List<LeaveRequest> getRequestsForEmployee(Long employeeId, LeaveStatus status) {
        employeeService.findById(employeeId);
        if (status != null) {
            return leaveRepo.findByEmployeeIdAndStatuses(employeeId, List.of(status));
        } else {
            return leaveRepo.findByEmployeeIdAndStatuses(employeeId, List.of(LeaveStatus.values()));
        }
    }
}

