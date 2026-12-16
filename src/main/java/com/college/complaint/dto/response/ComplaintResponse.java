package com.college.complaint.dto.response;

import com.college.complaint.entity.Complaint;
import com.college.complaint.enums.ComplaintStatus;
import com.college.complaint.enums.SolverType;

import java.time.LocalDateTime;
import java.util.List;

public class ComplaintResponse {

    private Long id;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String studentPhone;
    private String studentRollNumber;
    private Long solverId;
    private String solverName;
    private String solverEmail;
    private String solverPhone;
    private SolverType solverType;
    private String location;
    private String floor;
    private String room;
    private String category;
    private String description;
    private ComplaintStatus status;
    private String statusDisplay;
    private String priority;
    private String aiEstimatedTime;
    private String aiSuggestedCategory;
    private SolverType aiRecommendedSolverType;
    private String progressRemarks;
    private String resolutionDescription;
    private boolean escalated;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
    private List<MessageResponse> messages;

    public static ComplaintResponse fromEntity(Complaint complaint, boolean includeMessages) {
        ComplaintResponse dto = new ComplaintResponse();
        dto.setId(complaint.getId());
        if (complaint.getStudent() != null) {
            dto.setStudentId(complaint.getStudent().getId());
            dto.setStudentName(complaint.getStudent().getFullName());
            dto.setStudentEmail(complaint.getStudent().getEmail());
            dto.setStudentPhone(complaint.getStudent().getPhone());
            dto.setStudentRollNumber(complaint.getStudent().getRollNumber());
        }
        if (complaint.getAssignedSolver() != null) {
            dto.setSolverId(complaint.getAssignedSolver().getId());
            dto.setSolverName(complaint.getAssignedSolver().getFullName());
            dto.setSolverEmail(complaint.getAssignedSolver().getEmail());
            dto.setSolverPhone(complaint.getAssignedSolver().getPhone());
            dto.setSolverType(complaint.getAssignedSolver().getSolverType());
        }
        dto.setLocation(complaint.getLocationName());
        dto.setFloor(complaint.getFloor());
        dto.setRoom(complaint.getRoom());
        dto.setCategory(complaint.getCategory());
        dto.setDescription(complaint.getDescription());
        dto.setStatus(complaint.getStatus());
        dto.setStatusDisplay(complaint.getStatus().getDisplayName());
        dto.setPriority(complaint.getPriority());
        dto.setAiEstimatedTime(complaint.getAiEstimatedTime());
        dto.setAiSuggestedCategory(complaint.getAiSuggestedCategory());
        dto.setAiRecommendedSolverType(complaint.getAiRecommendedSolverType());
        dto.setProgressRemarks(complaint.getProgressRemarks());
        dto.setResolutionDescription(complaint.getResolutionDescription());
        dto.setEscalated(complaint.isEscalated());
        dto.setCreatedAt(complaint.getCreatedAt());
        dto.setUpdatedAt(complaint.getUpdatedAt());
        dto.setResolvedAt(complaint.getResolvedAt());
        if (includeMessages && complaint.getMessages() != null) {
            dto.setMessages(complaint.getMessages().stream()
                    .map(MessageResponse::fromEntity)
                    .toList());
        }
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public void setStudentEmail(String studentEmail) {
        this.studentEmail = studentEmail;
    }

    public String getStudentPhone() {
        return studentPhone;
    }

    public void setStudentPhone(String studentPhone) {
        this.studentPhone = studentPhone;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public void setStudentRollNumber(String studentRollNumber) {
        this.studentRollNumber = studentRollNumber;
    }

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

    public String getSolverEmail() {
        return solverEmail;
    }

    public void setSolverEmail(String solverEmail) {
        this.solverEmail = solverEmail;
    }

    public String getSolverPhone() {
        return solverPhone;
    }

    public void setSolverPhone(String solverPhone) {
        this.solverPhone = solverPhone;
    }

    public SolverType getSolverType() {
        return solverType;
    }

    public void setSolverType(SolverType solverType) {
        this.solverType = solverType;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getFloor() {
        return floor;
    }

    public void setFloor(String floor) {
        this.floor = floor;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public void setStatus(ComplaintStatus status) {
        this.status = status;
    }

    public String getStatusDisplay() {
        return statusDisplay;
    }

    public void setStatusDisplay(String statusDisplay) {
        this.statusDisplay = statusDisplay;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getAiEstimatedTime() {
        return aiEstimatedTime;
    }

    public void setAiEstimatedTime(String aiEstimatedTime) {
        this.aiEstimatedTime = aiEstimatedTime;
    }

    public String getAiSuggestedCategory() {
        return aiSuggestedCategory;
    }

    public void setAiSuggestedCategory(String aiSuggestedCategory) {
        this.aiSuggestedCategory = aiSuggestedCategory;
    }

    public SolverType getAiRecommendedSolverType() {
        return aiRecommendedSolverType;
    }

    public void setAiRecommendedSolverType(SolverType aiRecommendedSolverType) {
        this.aiRecommendedSolverType = aiRecommendedSolverType;
    }

    public String getProgressRemarks() {
        return progressRemarks;
    }

    public void setProgressRemarks(String progressRemarks) {
        this.progressRemarks = progressRemarks;
    }

    public String getResolutionDescription() {
        return resolutionDescription;
    }

    public void setResolutionDescription(String resolutionDescription) {
        this.resolutionDescription = resolutionDescription;
    }

    public boolean isEscalated() {
        return escalated;
    }

    public void setEscalated(boolean escalated) {
        this.escalated = escalated;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public List<MessageResponse> getMessages() {
        return messages;
    }

    public void setMessages(List<MessageResponse> messages) {
        this.messages = messages;
    }
}
