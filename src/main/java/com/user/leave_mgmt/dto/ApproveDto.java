package com.user.leave_mgmt.dto;

import lombok.Data;

@Data
public class ApproveDto {
    private String approver;

    public String getApprover() {
        return approver;
    }

    public void setApprover(String approver) {
        this.approver = approver;
    }

    public ApproveDto(String approver) {
        this.approver = approver;
    }

    public ApproveDto() {
    }
}