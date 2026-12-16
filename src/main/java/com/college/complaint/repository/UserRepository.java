package com.college.complaint.repository;

import com.college.complaint.entity.User;
import com.college.complaint.enums.Role;
import com.college.complaint.enums.SolverType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRollNumberIgnoreCase(String rollNumber);

    List<User> findByRoleOrderByFullNameAsc(Role role);

    List<User> findByRoleAndActiveTrueOrderByFullNameAsc(Role role);

    Optional<User> findFirstByRoleAndSolverTypeAndActiveTrue(Role role, SolverType solverType);

    long countByRole(Role role);
}
