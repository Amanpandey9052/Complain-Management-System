package com.college.complaint.service;

import com.college.complaint.dto.request.CreateStaffRequest;
import com.college.complaint.dto.request.UpdateProfileRequest;
import com.college.complaint.dto.request.UpdateUserRequest;
import com.college.complaint.dto.response.UserResponse;
import com.college.complaint.entity.User;
import com.college.complaint.enums.Role;
import com.college.complaint.exception.DuplicateResourceException;
import com.college.complaint.exception.UserNotFoundException;
import com.college.complaint.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Manages user profiles, role-based queries, and admin staff/account management.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User getEntityByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
    }

    public User getEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
    }

    @Transactional
    public UserResponse updateOwnProfile(String email, UpdateProfileRequest request) {
        User user = getEntityByEmail(email);
        user.setFullName(request.getFullName().trim());
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone().trim());
        }
        if (user.getRole() == Role.STUDENT) {
            if (request.getCourse() != null && !request.getCourse().isBlank()) {
                user.setCourse(request.getCourse().trim());
            }
            if (request.getBranch() != null && !request.getBranch().isBlank()) {
                user.setBranch(request.getBranch().trim());
            }
            if (request.getSemester() != null && !request.getSemester().isBlank()) {
                user.setSemester(request.getSemester().trim());
            }
        }
        return UserResponse.fromEntity(userRepository.save(user));
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::fromEntity)
                .toList();
    }

    public List<UserResponse> getUsersByRole(Role role) {
        return userRepository.findByRoleOrderByFullNameAsc(role).stream()
                .map(UserResponse::fromEntity)
                .toList();
    }

    @Transactional
    public UserResponse createStaffAccount(CreateStaffRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }
        if (request.getRole() == Role.STUDENT) {
            throw new IllegalArgumentException("Use student registration for STUDENT accounts");
        }
        if (request.getRole() == Role.SOLVER && request.getSolverType() == null) {
            throw new IllegalArgumentException("SolverType is required when creating a SOLVER account");
        }

        User staff = new User();
        staff.setFullName(request.getFullName().trim());
        staff.setEmail(email);
        staff.setPassword(passwordEncoder.encode(request.getPassword()));
        staff.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);
        staff.setRole(request.getRole());
        staff.setSolverType(request.getRole() == Role.SOLVER ? request.getSolverType() : null);
        staff.setActive(true);

        return UserResponse.fromEntity(userRepository.save(staff));
    }

    @Transactional
    public UserResponse updateUserByAdmin(Long userId, UpdateUserRequest request) {
        User user = getEntityById(userId);
        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone().trim());
        }
        if (request.getRole() != null) {
            if (request.getRole() == Role.SOLVER && request.getSolverType() == null && user.getSolverType() == null) {
                throw new IllegalArgumentException("SolverType is required for SOLVER role");
            }
            user.setRole(request.getRole());
            if (request.getRole() != Role.SOLVER) {
                user.setSolverType(null);
            }
        }
        if (request.getSolverType() != null && user.getRole() == Role.SOLVER) {
            user.setSolverType(request.getSolverType());
        }
        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }
        if (request.getCourse() != null) {
            user.setCourse(request.getCourse().trim());
        }
        if (request.getBranch() != null) {
            user.setBranch(request.getBranch().trim());
        }
        if (request.getSemester() != null) {
            user.setSemester(request.getSemester().trim());
        }
        return UserResponse.fromEntity(userRepository.save(user));
    }
}
