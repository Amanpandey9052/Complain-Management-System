package com.college.complaint.dto.response;

import com.college.complaint.enums.Role;
import com.college.complaint.enums.SolverType;

import java.util.List;

public class DashboardResponse {

    private Role role;
    private UserResponse user;
    private long totalComplaints;
    private long pendingCount;
    private long inProgressCount;
    private long resolvedCount;
    private long escalatedCount;
    private long totalStudents;
    private long totalSolvers;
    private List<SolverPerformanceItem> solverPerformance;
    private List<ComplaintResponse> complaints;

    public static class SolverPerformanceItem {
        private Long solverId;
        private String solverName;
        private SolverType solverType;
        private long totalAssigned;
        private long resolvedCount;
        private long pendingCount;

        public Long getSolverId() {
            return solverId;
        }

        public void setSolverId(Long solverId) {
            this.solverId = solverId;
        }

        public String getSolverName() {
            return solverName;
        }

        public void setSolverName(String solverName) {
            this.solverName = solverName;
        }

        public SolverType getSolverType() {
            return solverType;
        }

        public void setSolverType(SolverType solverType) {
            this.solverType = solverType;
        }

        public long getTotalAssigned() {
            return totalAssigned;
        }

        public void setTotalAssigned(long totalAssigned) {
            this.totalAssigned = totalAssigned;
        }

        public long getResolvedCount() {
            return resolvedCount;
        }

        public void setResolvedCount(long resolvedCount) {
            this.resolvedCount = resolvedCount;
        }

        public long getPendingCount() {
            return pendingCount;
        }

        public void setPendingCount(long pendingCount) {
            this.pendingCount = pendingCount;
        }
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public UserResponse getUser() {
        return user;
    }

    public void setUser(UserResponse user) {
        this.user = user;
    }

    public long getTotalComplaints() {
        return totalComplaints;
    }

    public void setTotalComplaints(long totalComplaints) {
        this.totalComplaints = totalComplaints;
    }

    public long getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(long pendingCount) {
        this.pendingCount = pendingCount;
    }

    public long getInProgressCount() {
        return inProgressCount;
    }

    public void setInProgressCount(long inProgressCount) {
        this.inProgressCount = inProgressCount;
    }

    public long getResolvedCount() {
        return resolvedCount;
    }

    public void setResolvedCount(long resolvedCount) {
        this.resolvedCount = resolvedCount;
    }

    public long getEscalatedCount() {
        return escalatedCount;
    }

    public void setEscalatedCount(long escalatedCount) {
        this.escalatedCount = escalatedCount;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getTotalSolvers() {
        return totalSolvers;
    }

    public void setTotalSolvers(long totalSolvers) {
        this.totalSolvers = totalSolvers;
    }

    public List<SolverPerformanceItem> getSolverPerformance() {
        return solverPerformance;
    }

    public void setSolverPerformance(List<SolverPerformanceItem> solverPerformance) {
        this.solverPerformance = solverPerformance;
    }

    public List<ComplaintResponse> getComplaints() {
        return complaints;
    }

    public void setComplaints(List<ComplaintResponse> complaints) {
        this.complaints = complaints;
    }
}
