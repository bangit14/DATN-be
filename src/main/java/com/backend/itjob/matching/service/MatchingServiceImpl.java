package com.backend.itjob.matching.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.backend.itjob.cv.entity.CV;
import com.backend.itjob.cv.entity.CvNorm;
import com.backend.itjob.cv.mapper.db.CVDbMapper;
import com.backend.itjob.cv.mapper.db.CvNormDbMapper;
import com.backend.itjob.job.entity.JobPost;
import com.backend.itjob.job.entity.JobPostNorm;
import com.backend.itjob.job.enums.PostStatus;
import com.backend.itjob.job.mapper.db.JobPostDbMapper;
import com.backend.itjob.job.mapper.db.JobPostNormDbMapper;
import com.backend.itjob.matching.dto.JobMatchResult;
import com.backend.itjob.matching.dto.JobMatchingRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MatchingServiceImpl implements MatchingService {

    private final CVDbMapper cvDbMapper;
    private final CvNormDbMapper cvNormDbMapper;
    private final JobPostDbMapper jobPostDbMapper;
    private final JobPostNormDbMapper jobPostNormDbMapper;

    @Override
    public List<JobMatchResult> matchJobs(Long userId, JobMatchingRequest request) {
        if (request == null || request.getCvId() == null) {
            throw new IllegalArgumentException("cvId is required");
        }

        CV cv = cvDbMapper.selectById(request.getCvId());
        if (cv == null || cv.getDeletedAt() != null) {
            throw new IllegalArgumentException("CV not found: " + request.getCvId());
        }
        if (!Objects.equals(cv.getCandidateUserId(), userId)) {
            throw new SecurityException("CV does not belong to user");
        }

        CvNorm cvNorm = cvNormDbMapper.selectOne(
                new LambdaQueryWrapper<CvNorm>().eq(CvNorm::getCvId, cv.getId())
        );
        if (cvNorm == null) {
            return Collections.emptyList();
        }

        Double cvLat = request.getDesiredLat();
        Double cvLon = request.getDesiredLon();
        Set<String> cvSkills = cvNorm.getSkillsNorm() != null
                ? new HashSet<>(cvNorm.getSkillsNorm())
                : Collections.emptySet();

        Instant now = Instant.now();
        List<JobPost> activePosts = jobPostDbMapper.selectList(
                new LambdaQueryWrapper<JobPost>()
                        .eq(JobPost::getStatus, PostStatus.ACTIVE)
                        .and(w -> w.isNull(JobPost::getExpiredAt).or().gt(JobPost::getExpiredAt, now))
        );
        if (activePosts == null || activePosts.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, JobPost> postMap = activePosts.stream()
                .collect(Collectors.toMap(JobPost::getId, Function.identity(), (a, b) -> a));

        List<JobPostNorm> jobNorms = jobPostNormDbMapper.selectList(
                new LambdaQueryWrapper<JobPostNorm>().in(JobPostNorm::getJobId, postMap.keySet())
        );
        if (jobNorms == null || jobNorms.isEmpty()) {
            return Collections.emptyList();
        }

        return jobNorms.stream()
                .map(norm -> calculateMatch(cvSkills, cvLat, cvLon, request, postMap.get(norm.getJobId()), norm))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(JobMatchResult::getScore).reversed())
                .collect(Collectors.toList());
    }

    private JobMatchResult calculateMatch(
            Set<String> cvSkills,
            Double cvLat,
            Double cvLon,
            JobMatchingRequest request,
            JobPost post,
            JobPostNorm jobNorm
    ) {
        if (post == null || jobNorm == null || jobNorm.getSkillsNorm() == null || jobNorm.getSkillsNorm().isEmpty()) {
            return null;
        }

        Set<String> jobSkills = new HashSet<>(jobNorm.getSkillsNorm());
        Set<String> matched = new HashSet<>(cvSkills);
        matched.retainAll(jobSkills);

        double skillScore = (double) matched.size() / jobSkills.size();

        Double distanceKm = null;
        double locationScore = 1.0;

        if (cvLat != null && cvLon != null && jobNorm.getLat() != null && jobNorm.getLon() != null) {
            distanceKm = haversine(cvLat, cvLon, jobNorm.getLat(), jobNorm.getLon());
            if (request.getMaxDistanceKm() != null && distanceKm > request.getMaxDistanceKm()) {
                return null;
            }
            locationScore =
                    distanceKm <= 5 ? 1.0 :
                            distanceKm <= 15 ? 0.7 :
                                    distanceKm <= 30 ? 0.4 : 0.1;
        }

        double finalScore = 0.7 * skillScore + 0.3 * locationScore;
        if (finalScore < 0.2) {
            return null;
        }

        return JobMatchResult.builder()
                .internshipPostId(post.getId())
                .companyId(post.getCompanyId())
                .score(round(finalScore))
                .skillScore(round(skillScore))
                .matchedSkills(new ArrayList<>(matched))
                .distanceKm(distanceKm != null ? round(distanceKm) : null)
                .locationScore(round(locationScore))
                .build();
    }

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * R * Math.asin(Math.sqrt(a));
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
