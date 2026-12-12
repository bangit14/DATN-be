package com.backend.itjob.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.backend.itjob.auth.dto.admin.AdminUserDetail;
import com.backend.itjob.auth.dto.admin.AdminUserSummary;
import com.backend.itjob.auth.dto.admin.PageResponse;
import com.backend.itjob.auth.dto.admin.UpdateUserRoleRequest;
import com.backend.itjob.auth.dto.admin.UpdateUserStatusRequest;
import com.backend.itjob.auth.dto.admin.CreateEmployerRequest;
import com.backend.itjob.auth.entity.UserAccount;


public interface AdminService extends IService<UserAccount> {
    PageResponse<AdminUserSummary> listUsers(String q, String role, String status, int page, int size);
    PageResponse<AdminUserSummary> listUsers(String q, String role, String status, int page, int size, String sortBy, String sortDir);
    AdminUserDetail getUserDetail(Long userId);
    AdminUserDetail updateUserStatus(Long userId, UpdateUserStatusRequest req);
    AdminUserDetail updateUserRole(Long userId, UpdateUserRoleRequest req);
    AdminUserDetail createEmployer(CreateEmployerRequest req);
    com.backend.itjob.auth.dto.admin.AdminDashboardStats getDashboardStats();
}
