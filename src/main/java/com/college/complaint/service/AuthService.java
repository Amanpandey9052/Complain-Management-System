package com.college.complaint.service;

import com.college.complaint.dto.request.LoginRequest;
import com.college.complaint.dto.request.RegisterRequest;
import com.college.complaint.dto.response.LoginResponse;
import com.college.complaint.dto.response.UserResponse;
import com.college.complaint.entity.User;
import com.college.complaint.enums.Role;
import com.college.complaint.exception.DuplicateResourceException;
import com.college.complaint.exception.UserNotFoundException;
import com.college.complaint.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles student registration, unified session-based login, and logout across all roles.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       SecurityContextRepository securityContextRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    @Transactional
    public LoginResponse registerStudent(RegisterRequest request,
                                         HttpServletRequest httpRequest,
                                         HttpServletResponse httpResponse) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        String normalizedRoll = request.getRollNumber().trim().toUpperCase();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }
        if (userRepository.existsByRollNumberIgnoreCase(normalizedRoll)) {
            throw new DuplicateResourceException("A student with this roll number is already registered");
        }

        User student = new User();
        student.setFullName(request.getFullName().trim());
        student.setEmail(normalizedEmail);
        student.setPassword(passwordEncoder.encode(request.getPassword()));
        student.setPhone(request.getPhone().trim());
        student.setRollNumber(normalizedRoll);
        student.setCourse(request.getCourse().trim());
        student.setBranch(request.getBranch().trim());
        student.setSemester(request.getSemester().trim());
        student.setRole(Role.STUDENT); // Public registration is strictly locked to STUDENT
        student.setActive(true);

        User saved = userRepository.save(student);

        // Establish Spring Security session immediately upon registration
        authenticateAndSaveSession(normalizedEmail, request.getPassword(), httpRequest, httpResponse);

        return new LoginResponse(
                "Registration successful",
                resolveRedirectUrl(saved.getRole()),
                UserResponse.fromEntity(saved)
        );
    }

    public LoginResponse login(LoginRequest request,
                               HttpServletRequest httpRequest,
                               HttpServletResponse httpResponse) {
        String email = request.getEmail().trim().toLowerCase();
        authenticateAndSaveSession(email, request.getPassword(), httpRequest, httpResponse);

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        return new LoginResponse(
                "Login successful",
                resolveRedirectUrl(user.getRole()),
                UserResponse.fromEntity(user)
        );
    }

    public UserResponse getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        User user = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException("Authenticated user no longer exists"));
        return UserResponse.fromEntity(user);
    }

    public void logout(HttpServletRequest request, HttpServletResponse response) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        new SecurityContextLogoutHandler().logout(request, response, auth);
    }

    public String resolveRedirectUrl(Role role) {
        return switch (role) {
            case ADMIN -> "/pages/admin-dashboard.html";
            case SOLVER -> "/pages/solver-dashboard.html";
            case STUDENT -> "/pages/dashboard.html";
        };
    }

    private void authenticateAndSaveSession(String email,
                                            String rawPassword,
                                            HttpServletRequest httpRequest,
                                            HttpServletResponse httpResponse) {
        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(email, rawPassword);
        Authentication authentication = authenticationManager.authenticate(token);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);
    }
}
