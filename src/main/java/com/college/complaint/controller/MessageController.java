package com.college.complaint.controller;

import com.college.complaint.dto.request.MessageRequest;
import com.college.complaint.dto.response.MessageResponse;
import com.college.complaint.entity.User;
import com.college.complaint.service.MessageService;
import com.college.complaint.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/complaints/{complaintId}/messages")
public class MessageController {

    private final MessageService messageService;
    private final UserService userService;

    public MessageController(MessageService messageService, UserService userService) {
        this.messageService = messageService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<MessageResponse>> getMessages(@PathVariable Long complaintId,
                                                             Authentication authentication) {
        User currentUser = userService.getEntityByEmail(authentication.getName());
        return ResponseEntity.ok(messageService.getMessages(complaintId, currentUser));
    }

    @PostMapping
    public ResponseEntity<MessageResponse> sendMessage(@PathVariable Long complaintId,
                                                       Authentication authentication,
                                                       @Valid @RequestBody MessageRequest request) {
        User currentUser = userService.getEntityByEmail(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(messageService.sendMessage(complaintId, currentUser, request));
    }
}
