package com.college.complaint.dto.request;

import jakarta.validation.constraints.NotBlank;

public class ComplaintStatusRequest {

    @NotBlank(message = "Status is required")
    private String status;

    private String progressRemarks;

    private String resolutionDescription;

    private Boolean escalated;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public Boolean getEscalated() {
        return escalated;
    }

    public void setEscalated(Boolean escalated) {
        this.escalated = escalated;
    }
}
