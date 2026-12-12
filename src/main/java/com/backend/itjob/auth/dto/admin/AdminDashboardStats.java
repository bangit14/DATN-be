package com.backend.itjob.auth.dto.admin;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminDashboardStats {
    private long totalUsers;
    private long totalCandidates;
    private long totalEmployers;
    private long activeUsers;
    private long bannedUsers;
    private long googleUsers;
    private long defaultUsers;
    private long totalJobs;
    private long pendingJobs;
    private List<Map<String, Object>> monthlyRegistrations;
}
