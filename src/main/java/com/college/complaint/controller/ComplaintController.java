package com.college.complaint.controller;

import com.college.complaint.dto.request.ComplaintRequest;
import com.college.complaint.dto.request.ComplaintStatusRequest;
import com.college.complaint.dto.response.ComplaintResponse;
import com.college.complaint.entity.User;
import com.college.complaint.service.AiComplaintAnalyzerService;
import com.college.complaint.service.ComplaintService;
import com.college.complaint.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;
    private final UserService userService;
    private final AiComplaintAnalyzerService aiAnalyzer;

    public ComplaintController(ComplaintService complaintService,
                               UserService userService,
                               AiComplaintAnalyzerService aiAnalyzer) {
        this.complaintService = complaintService;
        this.userService = userService;
        this.aiAnalyzer = aiAnalyzer;
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ComplaintResponse> createComplaint(Authentication authentication,
                                                             @Valid @RequestBody ComplaintRequest request) {
        User student = userService.getEntityByEmail(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(complaintService.createComplaint(student, request));
    }

    @PostMapping("/ai-analyze")
    public ResponseEntity<AiComplaintAnalyzerService.AiAnalysisResult> analyzePreview(@RequestBody Map<String, String> payload) {
        String category = payload.get("category");
        String location = payload.get("location");
        String description = payload.get("description");
        return ResponseEntity.ok(aiAnalyzer.analyze(category, location, description));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<ComplaintResponse>> getMyComplaints(
            Authentication authentication,
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        User student = userService.getEntityByEmail(authentication.getName());
        return ResponseEntity.ok(complaintService.getStudentComplaints(student.getId(), activeOnly));
    }

    @GetMapping("/assigned")
    @PreAuthorize("hasRole('SOLVER')")
    public ResponseEntity<List<ComplaintResponse>> getAssignedComplaints(
            Authentication authentication,
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        User solver = userService.getEntityByEmail(authentication.getName());
        return ResponseEntity.ok(complaintService.getSolverComplaints(solver.getId(), activeOnly));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplaintResponse> getComplaintById(@PathVariable Long id,
                                                              Authentication authentication) {
        User currentUser = userService.getEntityByEmail(authentication.getName());
        return ResponseEntity.ok(complaintService.getComplaintById(id, currentUser));
    }

    @PutMapping("/{id}/solver-status")
    @PreAuthorize("hasRole('SOLVER')")
    public ResponseEntity<ComplaintResponse> updateSolverStatus(@PathVariable Long id,
                                                                Authentication authentication,
                                                                @Valid @RequestBody ComplaintStatusRequest request) {
        User solver = userService.getEntityByEmail(authentication.getName());
        return ResponseEntity.ok(complaintService.updateStatusBySolver(id, solver, request));
    }
}
