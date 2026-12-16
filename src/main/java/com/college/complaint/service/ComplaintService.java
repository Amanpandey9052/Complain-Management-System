package com.college.complaint.service;

import com.college.complaint.dto.request.AssignComplaintRequest;
import com.college.complaint.dto.request.ComplaintRequest;
import com.college.complaint.dto.request.ComplaintStatusRequest;
import com.college.complaint.dto.response.ComplaintResponse;
import com.college.complaint.entity.Complaint;
import com.college.complaint.entity.Location;
import com.college.complaint.entity.User;
import com.college.complaint.enums.ComplaintStatus;
import com.college.complaint.enums.Role;
import com.college.complaint.enums.SolverType;
import com.college.complaint.exception.ComplaintNotFoundException;
import com.college.complaint.exception.InvalidComplaintStatusException;
import com.college.complaint.exception.UnauthorizedActionException;
import com.college.complaint.repository.ComplaintRepository;
import com.college.complaint.repository.LocationRepository;
import com.college.complaint.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Core business logic for complaint submission, AI routing, status lifecycle, and authorization.
 */
@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final AiComplaintAnalyzerService aiAnalyzer;

    public ComplaintService(ComplaintRepository complaintRepository,
                            UserRepository userRepository,
                            LocationRepository locationRepository,
                            AiComplaintAnalyzerService aiAnalyzer) {
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
        this.aiAnalyzer = aiAnalyzer;
    }

    @Transactional
    public ComplaintResponse createComplaint(User student, ComplaintRequest request) {
        if (student.getRole() != Role.STUDENT) {
            throw new UnauthorizedActionException("Only students can submit complaints");
        }

        String locationName = request.getLocation().trim();
        Location locationEntity = locationRepository.findByNameIgnoreCase(locationName).orElse(null);

        AiComplaintAnalyzerService.AiAnalysisResult aiResult =
                aiAnalyzer.analyze(request.getCategory(), locationName, request.getDescription());

        Complaint complaint = new Complaint();
        complaint.setStudent(student);
        complaint.setLocationEntity(locationEntity);
        complaint.setLocationName(locationEntity != null ? locationEntity.getName() : locationName);
        complaint.setFloor(normalizeOptional(request.getFloor()));
        complaint.setRoom(normalizeOptional(request.getRoom()));
        complaint.setCategory(aiResult.suggestedCategory());
        complaint.setDescription(request.getDescription().trim());
        complaint.setStatus(ComplaintStatus.PENDING);
        complaint.setPriority(aiResult.priority());
        complaint.setAiEstimatedTime(aiResult.estimatedTime());
        complaint.setAiSuggestedCategory(aiResult.suggestedCategory());
        complaint.setAiRecommendedSolverType(aiResult.recommendedSolverType());

        // Auto-assign an active solver matching the AI-recommended specialization if available
        userRepository.findFirstByRoleAndSolverTypeAndActiveTrue(Role.SOLVER, aiResult.recommendedSolverType())
                .ifPresent(complaint::setAssignedSolver);

        Complaint saved = complaintRepository.save(complaint);
        return ComplaintResponse.fromEntity(saved, true);
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getStudentComplaints(Long studentId, boolean activeOnly) {
        List<Complaint> list = activeOnly
                ? complaintRepository.findByStudentIdAndStatusNotOrderByCreatedAtDesc(studentId, ComplaintStatus.RESOLVED)
                : complaintRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        return list.stream()
                .map(c -> ComplaintResponse.fromEntity(c, true))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getSolverComplaints(Long solverId, boolean activeOnly) {
        List<Complaint> list = activeOnly
                ? complaintRepository.findByAssignedSolverIdAndStatusNotOrderByCreatedAtDesc(solverId, ComplaintStatus.RESOLVED)
                : complaintRepository.findByAssignedSolverIdOrderByCreatedAtDesc(solverId);
        return list.stream()
                .map(c -> ComplaintResponse.fromEntity(c, true))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getAllComplaints(String statusFilter, boolean escalatedOnly) {
        List<Complaint> list;
        if (escalatedOnly) {
            list = complaintRepository.findByEscalatedTrueOrderByCreatedAtDesc();
        } else if (statusFilter != null && !statusFilter.isBlank()) {
            ComplaintStatus status = ComplaintStatus.fromString(statusFilter);
            list = complaintRepository.findByStatusOrderByCreatedAtDesc(status);
        } else {
            list = complaintRepository.findAllByOrderByCreatedAtDesc();
        }
        return list.stream()
                .map(c -> ComplaintResponse.fromEntity(c, true))
                .toList();
    }

    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintById(Long complaintId, User currentUser) {
        Complaint complaint = getEntityById(complaintId);
        verifyViewAccess(complaint, currentUser);
        return ComplaintResponse.fromEntity(complaint, true);
    }

    @Transactional
    public ComplaintResponse updateStatusBySolver(Long complaintId, User solver, ComplaintStatusRequest request) {
        Complaint complaint = getEntityById(complaintId);
        if (solver.getRole() != Role.SOLVER || complaint.getAssignedSolver() == null
                || !complaint.getAssignedSolver().getId().equals(solver.getId())) {
            throw new UnauthorizedActionException("You are not authorized to modify complaints assigned to another solver");
        }

        ComplaintStatus newStatus = ComplaintStatus.fromString(request.getStatus());
        if (complaint.getStatus() == ComplaintStatus.RESOLVED && newStatus != ComplaintStatus.RESOLVED) {
            throw new InvalidComplaintStatusException("Resolved complaints cannot be reopened by a solver");
        }
        if (newStatus == ComplaintStatus.ESCALATED) {
            complaint.setEscalated(true);
        }

        applyStatusUpdate(complaint, newStatus, request);
        return ComplaintResponse.fromEntity(complaintRepository.save(complaint), true);
    }

    @Transactional
    public ComplaintResponse updateStatusByAdmin(Long complaintId, ComplaintStatusRequest request) {
        Complaint complaint = getEntityById(complaintId);
        ComplaintStatus newStatus = ComplaintStatus.fromString(request.getStatus());
        if (request.getEscalated() != null) {
            complaint.setEscalated(request.getEscalated());
        } else if (newStatus == ComplaintStatus.ESCALATED) {
            complaint.setEscalated(true);
        }
        applyStatusUpdate(complaint, newStatus, request);
        return ComplaintResponse.fromEntity(complaintRepository.save(complaint), true);
    }

    @Transactional
    public ComplaintResponse assignComplaint(Long complaintId, AssignComplaintRequest request) {
        Complaint complaint = getEntityById(complaintId);
        User solver = resolveSolverForAssignment(request);
        complaint.setAssignedSolver(solver);
        if (complaint.getStatus() == ComplaintStatus.RESOLVED) {
            throw new InvalidComplaintStatusException("Cannot reassign an already resolved complaint");
        }
        return ComplaintResponse.fromEntity(complaintRepository.save(complaint), true);
    }

    public Complaint getEntityById(Long complaintId) {
        return complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ComplaintNotFoundException("Complaint not found with id: " + complaintId));
    }

    public void verifyViewAccess(Complaint complaint, User user) {
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        if (user.getRole() == Role.STUDENT && complaint.getStudent().getId().equals(user.getId())) {
            return;
        }
        if (user.getRole() == Role.SOLVER && complaint.getAssignedSolver() != null
                && complaint.getAssignedSolver().getId().equals(user.getId())) {
            return;
        }
        throw new UnauthorizedActionException("You do not have permission to access this complaint");
    }

    private User resolveSolverForAssignment(AssignComplaintRequest request) {
        if (request.getSolverId() != null) {
            User solver = userRepository.findById(request.getSolverId())
                    .orElseThrow(() -> new IllegalArgumentException("Selected solver not found"));
            if (solver.getRole() != Role.SOLVER || !solver.isActive()) {
                throw new IllegalArgumentException("Selected user is not an active solver");
            }
            return solver;
        }
        if (request.getSolverType() != null) {
            SolverType type = request.getSolverType();
            return userRepository.findFirstByRoleAndSolverTypeAndActiveTrue(Role.SOLVER, type)
                    .orElseThrow(() -> new IllegalArgumentException("No active solver available for type: " + type));
        }
        throw new IllegalArgumentException("Either solverId or solverType must be provided");
    }

    private void applyStatusUpdate(Complaint complaint, ComplaintStatus newStatus, ComplaintStatusRequest request) {
        complaint.setStatus(newStatus);
        if (request.getProgressRemarks() != null && !request.getProgressRemarks().isBlank()) {
            complaint.setProgressRemarks(request.getProgressRemarks().trim());
        }
        if (newStatus == ComplaintStatus.RESOLVED) {
            if (request.getResolutionDescription() != null && !request.getResolutionDescription().isBlank()) {
                complaint.setResolutionDescription(request.getResolutionDescription().trim());
            } else if (complaint.getResolutionDescription() == null) {
                complaint.setResolutionDescription("Issue resolved by assigned staff.");
            }
            complaint.setResolvedAt(LocalDateTime.now());
            complaint.setEscalated(false);
        } else {
            complaint.setResolvedAt(null);
        }
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()
                || "No Floor Required".equalsIgnoreCase(value.trim())
                || "No Room Required".equalsIgnoreCase(value.trim())) {
            return null;
        }
        return value.trim();
    }
}
