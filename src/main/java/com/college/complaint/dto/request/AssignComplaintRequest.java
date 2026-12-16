package com.college.complaint.dto.request;

import com.college.complaint.enums.SolverType;

public class AssignComplaintRequest {

    private Long solverId;

    private SolverType solverType;

    public Long getSolverId() {
        return solverId;
    }

    public void setSolverId(Long solverId) {
        this.solverId = solverId;
    }

    public SolverType getSolverType() {
        return solverType;
    }

    public void setSolverType(SolverType solverType) {
        this.solverType = solverType;
    }
}
