package com.college.complaint.service;

import com.college.complaint.dto.request.MessageRequest;
import com.college.complaint.dto.response.MessageResponse;
import com.college.complaint.entity.Complaint;
import com.college.complaint.entity.Message;
import com.college.complaint.entity.User;
import com.college.complaint.repository.MessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Manages complaint-scoped communication between students, assigned solvers, and administrators.
 */
@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final ComplaintService complaintService;

    public MessageService(MessageRepository messageRepository, ComplaintService complaintService) {
        this.messageRepository = messageRepository;
        this.complaintService = complaintService;
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> getMessages(Long complaintId, User currentUser) {
        Complaint complaint = complaintService.getEntityById(complaintId);
        complaintService.verifyViewAccess(complaint, currentUser);
        return messageRepository.findByComplaintIdOrderByCreatedAtAsc(complaintId).stream()
                .map(MessageResponse::fromEntity)
                .toList();
    }

    @Transactional
    public MessageResponse sendMessage(Long complaintId, User currentUser, MessageRequest request) {
        Complaint complaint = complaintService.getEntityById(complaintId);
        complaintService.verifyViewAccess(complaint, currentUser);

        Message message = new Message();
        message.setComplaint(complaint);
        message.setSender(currentUser);
        message.setSenderName(currentUser.getFullName());
        message.setSenderRole(currentUser.getRole());
        message.setContent(request.getContent().trim());

        return MessageResponse.fromEntity(messageRepository.save(message));
    }
}
