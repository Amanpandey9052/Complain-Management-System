package com.college.complaint.dto.response;

import com.college.complaint.entity.Message;
import com.college.complaint.enums.Role;

import java.time.LocalDateTime;

public class MessageResponse {

    private Long id;
    private Long complaintId;
    private Long senderId;
    private String senderName;
    private Role senderRole;
    private String content;
    private LocalDateTime createdAt;

    public static MessageResponse fromEntity(Message message) {
        MessageResponse dto = new MessageResponse();
        dto.setId(message.getId());
        dto.setComplaintId(message.getComplaint().getId());
        dto.setSenderId(message.getSender().getId());
        dto.setSenderName(message.getSenderName());
        dto.setSenderRole(message.getSenderRole());
        dto.setContent(message.getContent());
        dto.setCreatedAt(message.getCreatedAt());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(Long complaintId) {
        this.complaintId = complaintId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public Role getSenderRole() {
        return senderRole;
    }

    public void setSenderRole(Role senderRole) {
        this.senderRole = senderRole;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
