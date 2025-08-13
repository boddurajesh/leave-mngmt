package com.user.leave_mgmt.controller;

import com.user.leave_mgmt.dto.ApproveDto;
import com.user.leave_mgmt.dto.LeaveApplyDto;
import com.user.leave_mgmt.entity.LeaveBalance;
import com.user.leave_mgmt.entity.LeaveRequest;
import com.user.leave_mgmt.enums.LeaveStatus;
import com.user.leave_mgmt.services.LeaveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class LeaveController {
    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @PostMapping("/employees/{id}/leaves")
    public ResponseEntity<LeaveRequest> apply(@PathVariable Long id, @Valid @RequestBody LeaveApplyDto dto) {
        LeaveRequest lr = leaveService.applyLeave(id, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(lr);
    }

    @PostMapping("/leaves/{id}/approve")
    @PreAuthorize("hasRole('MANAGER')")
    public LeaveRequest approve(@PathVariable Long id, @RequestBody ApproveDto dto) {
        String approver = dto != null && dto.getApprover() != null ? dto.getApprover() : "system";
        return leaveService.approveLeave(id, approver);
    }

    @PostMapping("/leaves/{id}/reject")
    public LeaveRequest reject(@PathVariable Long id, @RequestBody Map<String,String> body) {
        String approver = body.getOrDefault("approver", "system");
        String reason = body.getOrDefault("reason", "No reason provided");
        return leaveService.rejectLeave(id, approver, reason);
    }

    @GetMapping("/employees/{id}/balances")
    public List<LeaveBalance> balances(@PathVariable Long id, @RequestParam(required = false) Integer year) {
        return leaveService.getBalances(id, year);
    }

    @GetMapping("/employees/{id}/leaves")
    public List<LeaveRequest> requests(@PathVariable Long id, @RequestParam(required = false) LeaveStatus status) {
        return leaveService.getRequestsForEmployee(id, status);
    }
}

