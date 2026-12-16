package com.college.complaint.controller;

import com.college.complaint.dto.request.AssignComplaintRequest;
import com.college.complaint.dto.request.CategoryRequest;
import com.college.complaint.dto.request.ComplaintStatusRequest;
import com.college.complaint.dto.request.CreateStaffRequest;
import com.college.complaint.dto.request.LocationRequest;
import com.college.complaint.dto.request.UpdateUserRequest;
import com.college.complaint.dto.response.CategoryResponse;
import com.college.complaint.dto.response.ComplaintResponse;
import com.college.complaint.dto.response.LocationResponse;
import com.college.complaint.dto.response.UserResponse;
import com.college.complaint.enums.Role;
import com.college.complaint.service.CategoryService;
import com.college.complaint.service.ComplaintService;
import com.college.complaint.service.LocationService;
import com.college.complaint.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final ComplaintService complaintService;
    private final LocationService locationService;
    private final CategoryService categoryService;

    public AdminController(UserService userService,
                           ComplaintService complaintService,
                           LocationService locationService,
                           CategoryService categoryService) {
        this.userService = userService;
        this.complaintService = complaintService;
        this.locationService = locationService;
        this.categoryService = categoryService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getUsers(@RequestParam(required = false) Role role) {
        if (role != null) {
            return ResponseEntity.ok(userService.getUsersByRole(role));
        }
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/students")
    public ResponseEntity<List<UserResponse>> getStudents() {
        return ResponseEntity.ok(userService.getUsersByRole(Role.STUDENT));
    }

    @GetMapping("/solvers")
    public ResponseEntity<List<UserResponse>> getSolvers() {
        return ResponseEntity.ok(userService.getUsersByRole(Role.SOLVER));
    }

    @PostMapping("/staff")
    public ResponseEntity<UserResponse> createStaff(@Valid @RequestBody CreateStaffRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createStaffAccount(request));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id,
                                                   @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userService.updateUserByAdmin(id, request));
    }

    @GetMapping("/complaints")
    public ResponseEntity<List<ComplaintResponse>> getAllComplaints(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "false") boolean escalatedOnly) {
        return ResponseEntity.ok(complaintService.getAllComplaints(status, escalatedOnly));
    }

    @PutMapping("/complaints/{id}/assign")
    public ResponseEntity<ComplaintResponse> assignComplaint(@PathVariable Long id,
                                                             @RequestBody AssignComplaintRequest request) {
        return ResponseEntity.ok(complaintService.assignComplaint(id, request));
    }

    @PutMapping("/complaints/{id}/status")
    public ResponseEntity<ComplaintResponse> updateComplaintStatus(@PathVariable Long id,
                                                                   @Valid @RequestBody ComplaintStatusRequest request) {
        return ResponseEntity.ok(complaintService.updateStatusByAdmin(id, request));
    }

    @GetMapping("/locations")
    public ResponseEntity<List<LocationResponse>> getAllLocations() {
        return ResponseEntity.ok(locationService.getAllLocations());
    }

    @PostMapping("/locations")
    public ResponseEntity<LocationResponse> createLocation(@Valid @RequestBody LocationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(locationService.createLocation(request));
    }

    @PutMapping("/locations/{id}")
    public ResponseEntity<LocationResponse> updateLocation(@PathVariable Long id,
                                                           @Valid @RequestBody LocationRequest request) {
        return ResponseEntity.ok(locationService.updateLocation(id, request));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @PostMapping("/categories")
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.createCategory(request));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(@PathVariable Long id,
                                                           @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(categoryService.updateCategory(id, request));
    }
}
