package com.college.complaint.repository;

import com.college.complaint.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByComplaintIdOrderByCreatedAtAsc(Long complaintId);
}
