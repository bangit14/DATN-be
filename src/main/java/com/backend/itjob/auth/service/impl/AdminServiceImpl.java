package com.backend.itjob.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.backend.itjob.auth.dto.admin.AdminDashboardStats;
import com.backend.itjob.auth.dto.admin.AdminUserDetail;
import com.backend.itjob.auth.dto.admin.AdminUserSummary;
import com.backend.itjob.auth.dto.admin.PageResponse;
import com.backend.itjob.auth.dto.admin.UpdateUserRoleRequest;
import com.backend.itjob.auth.dto.admin.UpdateUserStatusRequest;
import com.backend.itjob.auth.dto.admin.CreateEmployerRequest;
import com.backend.itjob.auth.entity.RefreshToken;
import com.backend.itjob.auth.entity.UserAccount;
import com.backend.itjob.auth.enums.ErrorCode;
import com.backend.itjob.auth.enums.Role;
import com.backend.itjob.auth.enums.AccountStatus;
import com.backend.itjob.auth.exception.AppException;
import com.backend.itjob.auth.mapper.db.RefreshTokenMapper;
import com.backend.itjob.auth.mapper.db.UserAccountMapper;
import com.backend.itjob.auth.service.AdminService;
import com.backend.itjob.profile.dto.request.AutoCreateProfileRequest;
import com.backend.itjob.profile.dto.response.EmployerResponse;
import com.backend.itjob.profile.dto.response.candidate.CandidateResponse;
import com.backend.itjob.profile.service.CandidateService;
import com.backend.itjob.profile.service.EmployerService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminServiceImpl extends ServiceImpl<UserAccountMapper, UserAccount> implements AdminService {

    private final UserAccountMapper userAccountMapper;
    private final RefreshTokenMapper refreshTokenMapper;
    private final PasswordEncoder passwordEncoder;
    private final CandidateService candidateService;
    private final EmployerService employerService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AdminUserSummary> listUsers(String q, String role, String status, int page, int size) {
        Page<UserAccount> pageParam = new Page<>(page + 1, size);

        LambdaQueryWrapper<UserAccount> queryWrapper = new LambdaQueryWrapper<>();
        if (q != null && !q.isBlank()) {
            queryWrapper.like(UserAccount::getEmail, q.trim().toLowerCase());
        }
        if (role != null && !role.isBlank()) {
            try {
                queryWrapper.eq(UserAccount::getRole, Role.valueOf(role.toUpperCase()));
            } catch (IllegalArgumentException ignored) {}
        }
        if (status != null && !status.isBlank()) {
            try {
                queryWrapper.eq(UserAccount::getStatus, AccountStatus.valueOf(status.toUpperCase()));
            } catch (IllegalArgumentException ignored) {}
        }

        queryWrapper.orderByDesc(UserAccount::getCreatedAt);

        Page<UserAccount> p = userAccountMapper.selectPage(pageParam, queryWrapper);

        return PageResponse.<AdminUserSummary>builder()
                .items(p.getRecords().stream().map(this::toSummary).toList())
                .page(page)
                .size((int) p.getSize())
                .totalItems(p.getTotal())
                .totalPages((int) p.getPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AdminUserDetail getUserDetail(UUID userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        UserAccount user = userAccountMapper.selectById(userId);
        if (user == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }

        Long tokenCount = refreshTokenMapper.selectCount(
                new LambdaQueryWrapper<RefreshToken>().eq(RefreshToken::getAccountId, userId)
        );

        AdminUserDetail detail = toDetail(user, tokenCount != null ? tokenCount.intValue() : 0);
        fetchAndPopulateProfile(detail, user);
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminUserDetail updateUserStatus(UUID userId, UpdateUserStatusRequest req) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(req, "request must not be null");
        if (req.getStatus() == null) {
            throw new AppException(ErrorCode.INTERNAL_ERROR);
        }

        log.info("Updating user status for userId={} to status={}", userId, req.getStatus());

        UserAccount targetUser = userAccountMapper.selectById(userId);
        if (targetUser == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }

        if (targetUser.getRole() == Role.SUPER_ADMIN) {
            throw new AppException(ErrorCode.CANNOT_ACTION_ON_ADMIN);
        }

        targetUser.setStatus(req.getStatus());
        userAccountMapper.updateById(targetUser);
        if (req.getStatus() != AccountStatus.ACTIVE) {
            revokeAllRefreshTokens(userId);
        }

        Long tokenCount = refreshTokenMapper.selectCount(
                new LambdaQueryWrapper<RefreshToken>().eq(RefreshToken::getAccountId, userId)
        );
        AdminUserDetail detail = toDetail(targetUser, tokenCount != null ? tokenCount.intValue() : 0);
        fetchAndPopulateProfile(detail, targetUser);
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminUserDetail updateUserRole(UUID userId, UpdateUserRoleRequest req) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(req, "request must not be null");
        if (req.getRole() == null) {
            throw new AppException(ErrorCode.INTERNAL_ERROR);
        }

        log.info("Updating user role for userId={} to role={}", userId, req.getRole());

        UserAccount user = userAccountMapper.selectById(userId);
        if (user == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }

        // Admin accounts (incl. the caller's own) can neither be demoted nor locked out through this API.
        if (user.getRole() == Role.SUPER_ADMIN) {
            throw new AppException(ErrorCode.CANNOT_ACTION_ON_ADMIN);
        }
        // An employer is created with its company (createEmployer) and stays bound to it.
        if (user.getRole() == Role.EMPLOYER || req.getRole() == Role.EMPLOYER) {
            throw new AppException(ErrorCode.EMPLOYER_ROLE_LOCKED);
        }

        user.setRole(req.getRole());
        userAccountMapper.updateById(user);
        revokeAllRefreshTokens(userId); // forces a re-login so the new role takes effect

        Long tokenCount = refreshTokenMapper.selectCount(
                new LambdaQueryWrapper<RefreshToken>().eq(RefreshToken::getAccountId, userId)
        );
        AdminUserDetail detail = toDetail(user, tokenCount != null ? tokenCount.intValue() : 0);
        fetchAndPopulateProfile(detail, user);
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminUserDetail createEmployer(CreateEmployerRequest req) {
        Objects.requireNonNull(req, "request must not be null");

        String email = req.getEmail().trim().toLowerCase();
        if (userAccountMapper.exists(new LambdaQueryWrapper<UserAccount>().eq(UserAccount::getEmail, email))) {
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setRole(Role.EMPLOYER);
        user.setAccountType(com.backend.itjob.auth.enums.AccountType.DEFAULT);
        user.setStatus(AccountStatus.ACTIVE);
        user.setCreatedAt(java.time.Instant.now());
        user.setUpdatedAt(java.time.Instant.now());
        userAccountMapper.insert(user);

        try {
            ensureEmployerProfile(user, req);
        } catch (RuntimeException ex) {
            userAccountMapper.deleteById(user.getId());
            throw ex;
        }

        AdminUserDetail detail = toDetail(user, 0);
        fetchAndPopulateProfile(detail, user);
        return detail;
    }

    private void revokeAllRefreshTokens(UUID userId) {
        refreshTokenMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<RefreshToken>()
                .set(RefreshToken::isRevoked, true)
                .eq(RefreshToken::getAccountId, userId));
    }

    private void ensureEmployerProfile(UserAccount user, CreateEmployerRequest req) {
        AutoCreateProfileRequest profileRequest = AutoCreateProfileRequest.builder()
                .userId(user.getId())
                .fullName(req.getFullName())
                .email(user.getEmail())
                .phone(req.getPhone())
                .companyName(req.getCompanyName())
                .companyTaxCode(req.getCompanyTaxCode())
                .companyIndustry(req.getCompanyIndustry())
                .companyDescription(req.getCompanyDescription())
                .companyLogoUrl(req.getCompanyLogoUrl())
                .companyWebsiteUrl(req.getCompanyWebsiteUrl())
                .companyAddress(req.getCompanyAddress())
                .companySize(req.getCompanySize())
                .build();
        try {
            employerService.autoCreateProfile(profileRequest);
            log.info("Ensured employer profile for userId={}", user.getId());
        } catch (Exception ex) {
            log.error("Could not create employer profile for userId={}: {}", user.getId(), ex.getMessage(), ex);
            throw new AppException(ErrorCode.PROFILE_CREATION_FAILED,
                    "Không thể tạo hồ sơ nhà tuyển dụng cho tài khoản mới.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardStats getDashboardStats() {
        long totalUsers = userAccountMapper.selectCount(null);
        long totalCandidates = userAccountMapper.selectCount(
                new LambdaQueryWrapper<UserAccount>().eq(UserAccount::getRole, Role.CANDIDATE)
        );
        long totalEmployers = userAccountMapper.selectCount(
                new LambdaQueryWrapper<UserAccount>().eq(UserAccount::getRole, Role.EMPLOYER)
        );
        long activeUsers = userAccountMapper.selectCount(
                new LambdaQueryWrapper<UserAccount>().eq(UserAccount::getStatus, AccountStatus.ACTIVE)
        );
        long bannedUsers = userAccountMapper.selectCount(
                new LambdaQueryWrapper<UserAccount>().eq(UserAccount::getStatus, AccountStatus.BANNED)
        );

        return AdminDashboardStats.builder()
                .totalUsers(totalUsers)
                .totalCandidates(totalCandidates)
                .totalEmployers(totalEmployers)
                .activeUsers(activeUsers)
                .bannedUsers(bannedUsers)
                .build();
    }

    private void fetchAndPopulateProfile(AdminUserDetail detail, UserAccount user) {
        if (user.getRole() == null) return;
        try {
            String roleName = user.getRole().name();
            if ("CANDIDATE".equalsIgnoreCase(roleName) || "STUDENT".equalsIgnoreCase(roleName)) {
                CandidateResponse profile = candidateService.getByUserId(user.getId());
                if (profile != null) {
                    Map<String, Object> data = objectMapper.convertValue(profile, new TypeReference<>() {});
                    detail.setCandidateProfile(data);
                    detail.setFullName(profile.getFullName());
                    detail.setPhone(profile.getPhone());
                    detail.setAvatarUrl(profile.getAvatarUrl());
                    detail.setAddress(profile.getAddress());
                    detail.setBio(profile.getBio());
                }
            } else if ("EMPLOYER".equalsIgnoreCase(roleName)) {
                EmployerResponse profile = employerService.getByUserId(user.getId());
                if (profile != null) {
                    Map<String, Object> data = objectMapper.convertValue(profile, new TypeReference<>() {});
                    detail.setEmployerProfile(data);
                    detail.setFullName(profile.getName());
                    detail.setPhone((String) data.get("phone"));
                    detail.setAvatarUrl((String) data.get("avatarUrl"));

                    if (profile.getCompany() != null) {
                        Map<String, Object> compMap = objectMapper.convertValue(profile.getCompany(), new TypeReference<>() {});
                        detail.setCompany(compMap);
                        detail.setCompanyName(profile.getCompany().getName());
                        if (detail.getAddress() == null) {
                            detail.setAddress(profile.getCompany().getAddress());
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Could not fetch profile for user {}: {}", user.getId(), e.getMessage());
        }
    }

    private AdminUserSummary toSummary(UserAccount u) {
        return AdminUserSummary.builder()
                .id(u.getId())
                .email(u.getEmail())
                .role(u.getRole())
                .accountType(u.getAccountType())
                .status(u.getStatus())
                .createdAt(u.getCreatedAt())
                .updatedAt(u.getUpdatedAt())
                .build();
    }

    private AdminUserDetail toDetail(UserAccount u, int tokenCount) {
        return AdminUserDetail.builder()
                .id(u.getId())
                .email(u.getEmail())
                .role(u.getRole())
                .accountType(u.getAccountType())
                .status(u.getStatus())
                .createdAt(u.getCreatedAt())
                .updatedAt(u.getUpdatedAt())
                .refreshTokenCount(tokenCount)
                .build();
    }
}
