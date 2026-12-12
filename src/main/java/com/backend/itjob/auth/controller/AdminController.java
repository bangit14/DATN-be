package com.backend.itjob.auth.controller;

import com.backend.itjob.auth.dto.admin.UpdateUserRoleRequest;
import com.backend.itjob.auth.dto.admin.UpdateUserStatusRequest;
import com.backend.itjob.auth.dto.admin.CreateEmployerRequest;
import com.backend.itjob.common.dto.ApiResponse;
import com.backend.itjob.auth.enums.AccountStatus;
import com.backend.itjob.auth.enums.Role;
import com.backend.itjob.auth.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/auth/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    // ========== A) USERS ==========
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<?>> listUsers(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "role", required = false) String role,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestParam(name = "sortBy", defaultValue = "createdAt") String sortBy,
            @RequestParam(name = "sortDir", defaultValue = "desc") String sortDir
    ) {
        return ResponseEntity.ok(ApiResponse.success("ADMIN_200", "List users success",
                adminService.listUsers(q, role, status, page, size, sortBy, sortDir)));
    }


    @GetMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<?>> getUserDetail(@PathVariable("userId") Long userId) {
        return ResponseEntity.ok(ApiResponse.success("ADMIN_201", "Get user detail success",
                adminService.getUserDetail(userId)));
    }

    // ========== B) STATUS ==========
    @PatchMapping("/users/{userId}/status")
    public ResponseEntity<ApiResponse<?>> updateUserStatus(
            @PathVariable("userId") Long userId,
            @RequestBody UpdateUserStatusRequest req
    ) {
        return ResponseEntity.ok(ApiResponse.success("ADMIN_203", "Update user status success",
                adminService.updateUserStatus(userId, req)));
    }

    // ========== C) ROLE ==========
    @PatchMapping("/users/{userId}/role")
    public ResponseEntity<ApiResponse<?>> updateUserRole(
            @PathVariable("userId") Long userId,
            @RequestBody UpdateUserRoleRequest req
    ) {
        return ResponseEntity.ok(ApiResponse.success("ADMIN_204", "Update user role success",
                adminService.updateUserRole(userId, req)));
    }

    @PostMapping("/users/employers")
    public ResponseEntity<ApiResponse<?>> createEmployer(
            @jakarta.validation.Valid @RequestBody CreateEmployerRequest req
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "ADMIN_206",
                "Create employer account success",
                adminService.createEmployer(req)
        ));
    }

    // ========== D) DASHBOARD STATS ==========
    @GetMapping("/dashboard-stats")
    public ResponseEntity<ApiResponse<?>> getDashboardStats() {
        return ResponseEntity.ok(ApiResponse.success("ADMIN_205", "Get dashboard stats success",
                adminService.getDashboardStats()));
    }

}
