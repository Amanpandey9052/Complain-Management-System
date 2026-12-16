package com.college.complaint.repository;

import com.college.complaint.entity.Complaint;
import com.college.complaint.enums.ComplaintStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<Complaint> findByStudentIdAndStatusNotOrderByCreatedAtDesc(Long studentId, ComplaintStatus status);

    List<Complaint> findByAssignedSolverIdOrderByCreatedAtDesc(Long solverId);

    List<Complaint> findByAssignedSolverIdAndStatusNotOrderByCreatedAtDesc(Long solverId, ComplaintStatus status);

    List<Complaint> findAllByOrderByCreatedAtDesc();

    List<Complaint> findByStatusOrderByCreatedAtDesc(ComplaintStatus status);

    List<Complaint> findByEscalatedTrueOrderByCreatedAtDesc();

    long countByStatus(ComplaintStatus status);

    long countByEscalatedTrue();

    long countByAssignedSolverId(Long solverId);

    long countByAssignedSolverIdAndStatus(Long solverId, ComplaintStatus status);

    long countByStudentId(Long studentId);

    long countByStudentIdAndStatus(Long studentId, ComplaintStatus status);
}
