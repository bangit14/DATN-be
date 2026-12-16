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
import com.backend.itjob.auth.entity.UserAccount;
import com.backend.itjob.auth.enums.AccountType;
import com.backend.itjob.auth.enums.ErrorCode;
import com.backend.itjob.auth.enums.Role;
import com.backend.itjob.auth.enums.AccountStatus;
import com.backend.itjob.auth.exception.AppException;
import com.backend.itjob.auth.mapper.db.UserAccountMapper;
import com.backend.itjob.auth.service.AdminService;
import com.backend.itjob.auth.service.TokenService;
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

import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminServiceImpl extends ServiceImpl<UserAccountMapper, UserAccount> implements AdminService {

    private final UserAccountMapper userAccountMapper;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final CandidateService candidateService;
    private final EmployerService employerService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AdminUserSummary> listUsers(String q, String role, String status, int page, int size) {
        return listUsers(q, role, status, page, size, "createdAt", "desc");
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AdminUserSummary> listUsers(String q, String role, String status, int page, int size, String sortBy, String sortDir) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        Page<UserAccount> pageParam = new Page<>(safePage + 1, safeSize);

        LambdaQueryWrapper<UserAccount> queryWrapper = new LambdaQueryWrapper<>();
        if (q != null && !q.isBlank()) {
            queryWrapper.apply("LOWER(email) LIKE LOWER({0})", "%" + q.trim() + "%");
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

        boolean asc = "asc".equalsIgnoreCase(sortDir);
        String key = sortBy == null ? "createdAt" : sortBy.trim();
        switch (key) {
            case "id" -> queryWrapper.orderBy(true, asc, UserAccount::getId);
            case "email" -> queryWrapper.orderBy(true, asc, UserAccount::getEmail).orderByDesc(UserAccount::getId);
            case "accountType" -> queryWrapper.orderBy(true, asc, UserAccount::getAccountType).orderByDesc(UserAccount::getId);
            case "role" -> queryWrapper.orderBy(true, asc, UserAccount::getRole).orderByDesc(UserAccount::getId);
            case "status" -> queryWrapper.orderBy(true, asc, UserAccount::getStatus).orderByDesc(UserAccount::getId);
            case "updatedAt" -> queryWrapper.orderBy(true, asc, UserAccount::getUpdatedAt).orderByDesc(UserAccount::getId);
            default -> queryWrapper.orderBy(true, asc, UserAccount::getCreatedAt).orderByDesc(UserAccount::getId);
        }

        Page<UserAccount> p = userAccountMapper.selectPage(pageParam, queryWrapper);

        return PageResponse.<AdminUserSummary>builder()
                .items(p.getRecords().stream().map(this::toSummary).toList())
                .page(safePage)
                .size((int) p.getSize())
                .totalItems(p.getTotal())
                .totalPages((int) p.getPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AdminUserDetail getUserDetail(Long userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        UserAccount user = userAccountMapper.selectById(userId);
        if (user == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }

        int tokenCount = tokenService.countActiveRefreshTokens(userId);
        AdminUserDetail detail = toDetail(user, tokenCount);
        fetchAndPopulateProfile(detail, user);
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminUserDetail updateUserStatus(Long userId, UpdateUserStatusRequest req) {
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

        if (targetUser.getRole() == Role.ADMIN) {
            throw new AppException(ErrorCode.CANNOT_ACTION_ON_ADMIN);
        }

        targetUser.setStatus(req.getStatus());
        userAccountMapper.updateById(targetUser);
        if (req.getStatus() != AccountStatus.ACTIVE) {
            tokenService.revokeAllRefreshTokens(userId);
        }

        int tokenCount = tokenService.countActiveRefreshTokens(userId);
        AdminUserDetail detail = toDetail(targetUser, tokenCount);
        fetchAndPopulateProfile(detail, targetUser);
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminUserDetail updateUserRole(Long userId, UpdateUserRoleRequest req) {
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
        if (user.getRole() == Role.ADMIN) {
            throw new AppException(ErrorCode.CANNOT_ACTION_ON_ADMIN);
        }
        // An employer is created in a company, new or existing (createEmployer), and stays bound to it.
        if (user.getRole() == Role.EMPLOYER || req.getRole() == Role.EMPLOYER) {
            throw new AppException(ErrorCode.EMPLOYER_ROLE_LOCKED);
        }

        user.setRole(req.getRole());
        userAccountMapper.updateById(user);
        tokenService.revokeAllRefreshTokens(userId); // forces a re-login so the new role takes effect

        int tokenCount = tokenService.countActiveRefreshTokens(userId);
        AdminUserDetail detail = toDetail(user, tokenCount);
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

    private void ensureEmployerProfile(UserAccount user, CreateEmployerRequest req) {
        AutoCreateProfileRequest profileRequest = AutoCreateProfileRequest.builder()
                .userId(user.getId())
                .fullName(req.getFullName())
                .email(user.getEmail())
                .phone(req.getPhone())
                .companyId(req.getCompanyId())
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
        } catch (com.backend.itjob.profile.exception.AppException ex) {
            throw ex; // company not found / name taken: the admin must see which one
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
        long googleUsers = userAccountMapper.selectCount(
                new LambdaQueryWrapper<UserAccount>().eq(UserAccount::getAccountType, AccountType.GOOGLE)
        );
        long defaultUsers = userAccountMapper.selectCount(
                new LambdaQueryWrapper<UserAccount>().eq(UserAccount::getAccountType, AccountType.DEFAULT)
        );

        ZoneId zone = ZoneId.systemDefault();
        YearMonth currentMonth = YearMonth.now(zone);
        YearMonth startMonth = currentMonth.minusMonths(5);
        Instant startInstant = startMonth.atDay(1).atStartOfDay(zone).toInstant();

        List<UserAccount> recentUsers = userAccountMapper.selectList(
                new LambdaQueryWrapper<UserAccount>()
                        .select(UserAccount::getCreatedAt, UserAccount::getRole)
                        .ge(UserAccount::getCreatedAt, startInstant)
        );

        Map<YearMonth, long[]> countsByMonth = new LinkedHashMap<>();
        for (int i = 0; i < 6; i++) {
            countsByMonth.put(startMonth.plusMonths(i), new long[]{0L, 0L, 0L});
        }
        if (recentUsers != null) {
            for (UserAccount u : recentUsers) {
                if (u.getCreatedAt() == null) continue;
                YearMonth ym = YearMonth.from(u.getCreatedAt().atZone(zone));
                long[] arr = countsByMonth.get(ym);
                if (arr != null) {
                    arr[0]++;
                    if (u.getRole() == Role.CANDIDATE) arr[1]++;
                    else if (u.getRole() == Role.EMPLOYER) arr[2]++;
                }
            }
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM/yyyy");
        List<Map<String, Object>> monthlyRegistrations = new ArrayList<>();
        for (Map.Entry<YearMonth, long[]> entry : countsByMonth.entrySet()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("month", entry.getKey().format(fmt));
            row.put("total", entry.getValue()[0]);
            row.put("candidates", entry.getValue()[1]);
            row.put("employers", entry.getValue()[2]);
            monthlyRegistrations.add(row);
        }

        return AdminDashboardStats.builder()
                .totalUsers(totalUsers)
                .totalCandidates(totalCandidates)
                .totalEmployers(totalEmployers)
                .activeUsers(activeUsers)
                .bannedUsers(bannedUsers)
                .googleUsers(googleUsers)
                .defaultUsers(defaultUsers)
                .monthlyRegistrations(monthlyRegistrations)
                .build();
    }

    private void fetchAndPopulateProfile(AdminUserDetail detail, UserAccount user) {
        if (user.getRole() == null) return;
        try {
            String roleName = user.getRole().name();
            if ("CANDIDATE".equalsIgnoreCase(roleName)) {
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
