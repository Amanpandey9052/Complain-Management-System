package com.college.complaint.service;

import com.college.complaint.dto.response.ComplaintResponse;
import com.college.complaint.dto.response.DashboardResponse;
import com.college.complaint.dto.response.UserResponse;
import com.college.complaint.entity.User;
import com.college.complaint.enums.ComplaintStatus;
import com.college.complaint.enums.Role;
import com.college.complaint.repository.ComplaintRepository;
import com.college.complaint.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Aggregates role-specific dashboard metrics and complaint summaries.
 */
@Service
public class DashboardService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final ComplaintService complaintService;

    public DashboardService(ComplaintRepository complaintRepository,
                            UserRepository userRepository,
                            ComplaintService complaintService) {
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.complaintService = complaintService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(User user) {
        DashboardResponse response = new DashboardResponse();
        response.setRole(user.getRole());
        response.setUser(UserResponse.fromEntity(user));

        switch (user.getRole()) {
            case STUDENT -> populateStudentDashboard(user, response);
            case SOLVER -> populateSolverDashboard(user, response);
            case ADMIN -> populateAdminDashboard(response);
        }
        return response;
    }

    private void populateStudentDashboard(User student, DashboardResponse response) {
        List<ComplaintResponse> complaints = complaintService.getStudentComplaints(student.getId(), false);
        long pending = complaintRepository.countByStudentIdAndStatus(student.getId(), ComplaintStatus.PENDING);
        long inProgress = complaintRepository.countByStudentIdAndStatus(student.getId(), ComplaintStatus.IN_PROGRESS);
        long resolved = complaintRepository.countByStudentIdAndStatus(student.getId(), ComplaintStatus.RESOLVED);
        long escalated = complaintRepository.countByStudentIdAndStatus(student.getId(), ComplaintStatus.ESCALATED);

        response.setTotalComplaints(complaints.size());
        response.setPendingCount(pending);
        response.setInProgressCount(inProgress);
        response.setResolvedCount(resolved);
        response.setEscalatedCount(escalated);
        response.setComplaints(complaints);
    }

    private void populateSolverDashboard(User solver, DashboardResponse response) {
        List<ComplaintResponse> complaints = complaintService.getSolverComplaints(solver.getId(), false);
        long pending = complaintRepository.countByAssignedSolverIdAndStatus(solver.getId(), ComplaintStatus.PENDING);
        long inProgress = complaintRepository.countByAssignedSolverIdAndStatus(solver.getId(), ComplaintStatus.IN_PROGRESS);
        long resolved = complaintRepository.countByAssignedSolverIdAndStatus(solver.getId(), ComplaintStatus.RESOLVED);
        long escalated = complaintRepository.countByAssignedSolverIdAndStatus(solver.getId(), ComplaintStatus.ESCALATED);

        response.setTotalComplaints(complaints.size());
        response.setPendingCount(pending);
        response.setInProgressCount(inProgress);
        response.setResolvedCount(resolved);
        response.setEscalatedCount(escalated);
        response.setComplaints(complaints);
    }

    private void populateAdminDashboard(DashboardResponse response) {
        List<ComplaintResponse> complaints = complaintService.getAllComplaints(null, false);
        response.setTotalComplaints(complaintRepository.count());
        response.setPendingCount(complaintRepository.countByStatus(ComplaintStatus.PENDING));
        response.setInProgressCount(complaintRepository.countByStatus(ComplaintStatus.IN_PROGRESS));
        response.setResolvedCount(complaintRepository.countByStatus(ComplaintStatus.RESOLVED));
        response.setEscalatedCount(complaintRepository.countByEscalatedTrue());
        response.setTotalStudents(userRepository.countByRole(Role.STUDENT));
        response.setTotalSolvers(userRepository.countByRole(Role.SOLVER));
        response.setComplaints(complaints);

        List<User> solvers = userRepository.findByRoleOrderByFullNameAsc(Role.SOLVER);
        List<DashboardResponse.SolverPerformanceItem> perf = solvers.stream().map(solver -> {
            DashboardResponse.SolverPerformanceItem item = new DashboardResponse.SolverPerformanceItem();
            item.setSolverId(solver.getId());
            item.setSolverName(solver.getFullName());
            item.setSolverType(solver.getSolverType());
            long total = complaintRepository.countByAssignedSolverId(solver.getId());
            long resolved = complaintRepository.countByAssignedSolverIdAndStatus(solver.getId(), ComplaintStatus.RESOLVED);
            item.setTotalAssigned(total);
            item.setResolvedCount(resolved);
            item.setPendingCount(total - resolved);
            return item;
        }).toList();
        response.setSolverPerformance(perf);
    }
}
