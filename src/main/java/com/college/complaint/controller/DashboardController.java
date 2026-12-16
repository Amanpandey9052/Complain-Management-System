package com.college.complaint.controller;

import com.college.complaint.dto.response.DashboardResponse;
import com.college.complaint.entity.User;
import com.college.complaint.service.DashboardService;
import com.college.complaint.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserService userService;

    public DashboardController(DashboardService dashboardService, UserService userService) {
        this.dashboardService = dashboardService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(Authentication authentication) {
        User currentUser = userService.getEntityByEmail(authentication.getName());
        return ResponseEntity.ok(dashboardService.getDashboard(currentUser));
    }
}
