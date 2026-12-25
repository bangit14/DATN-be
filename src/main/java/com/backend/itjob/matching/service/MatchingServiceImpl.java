package com.backend.itjob.matching.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.backend.itjob.cv.entity.CV;
import com.backend.itjob.cv.entity.CvNorm;
import com.backend.itjob.cv.mapper.db.CVDbMapper;
import com.backend.itjob.cv.mapper.db.CvNormDbMapper;
import com.backend.itjob.cv.util.CvProfileParser;
import com.backend.itjob.job.entity.JobPost;
import com.backend.itjob.job.entity.JobPostNorm;
import com.backend.itjob.job.entity.JobSkill;
import com.backend.itjob.job.entity.Skill;
import com.backend.itjob.job.enums.PostStatus;
import com.backend.itjob.job.mapper.db.JobPostDbMapper;
import com.backend.itjob.job.mapper.db.JobPostNormDbMapper;
import com.backend.itjob.job.mapper.db.JobSkillDbMapper;
import com.backend.itjob.job.mapper.db.SkillDbMapper;
import com.backend.itjob.matching.dto.JobMatchResult;
import com.backend.itjob.matching.dto.JobMatchingRequest;
import com.backend.itjob.profile.dto.response.candidate.skill.CandidateSkillResponse;
import com.backend.itjob.profile.service.CandidateSkillService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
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
    private final JobSkillDbMapper jobSkillDbMapper;
    private final SkillDbMapper skillDbMapper;
    private final CandidateSkillService candidateSkillService;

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

        Double cvLat = request.getDesiredLat();
        Double cvLon = request.getDesiredLon();
        Set<String> cvSkills = new LinkedHashSet<>();
        if (cvNorm != null && cvNorm.getSkillsNorm() != null) {
            cvNorm.getSkillsNorm().stream()
                    .filter(StringUtils::isNotBlank)
                    .map(s -> s.strip().toLowerCase(Locale.ROOT))
                    .forEach(cvSkills::add);
        }
        candidateSkillService.getAllByCandidate(userId).stream()
                .map(CandidateSkillResponse::getSkillName)
                .filter(StringUtils::isNotBlank)
                .map(s -> s.strip().toLowerCase(Locale.ROOT))
                .forEach(cvSkills::add);
        String cvText = StringUtils.firstNonBlank(cv.getRawText(), cv.getContentJson());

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

        List<JobPostNorm> existingNorms = jobPostNormDbMapper.selectList(
                new LambdaQueryWrapper<JobPostNorm>().in(JobPostNorm::getJobId, postMap.keySet())
        );
        Map<Long, JobPostNorm> normByJobId = existingNorms == null ? new HashMap<>()
                : existingNorms.stream().collect(Collectors.toMap(JobPostNorm::getJobId, Function.identity(), (a, b) -> a));

        Map<Long, List<String>> skillsByJobId = jobSkillNames(postMap.keySet());

        return activePosts.stream()
                .map(post -> calculateMatch(cvText, cvSkills, cvLat, cvLon, request, post,
                        skillsByJobId.get(post.getId()), normByJobId.get(post.getId())))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(JobMatchResult::getScore).reversed())
                .collect(Collectors.toList());
    }

    /** The skills shown on the job page. job_norms is not used for them: its seeded names are not in the catalog. */
    private Map<Long, List<String>> jobSkillNames(Collection<Long> jobIds) {
        List<JobSkill> jobSkills = jobSkillDbMapper.selectList(
                new LambdaQueryWrapper<JobSkill>().in(JobSkill::getJobId, jobIds)
        );
        if (jobSkills.isEmpty()) return Map.of();
        Map<Long, String> names = skillDbMapper.selectBatchIds(
                        jobSkills.stream().map(JobSkill::getSkillId).collect(Collectors.toSet())).stream()
                .collect(Collectors.toMap(Skill::getId, Skill::getName));
        return jobSkills.stream()
                .filter(js -> names.containsKey(js.getSkillId()))
                .collect(Collectors.groupingBy(JobSkill::getJobId,
                        Collectors.mapping(js -> names.get(js.getSkillId()), Collectors.toList())));
    }

    private JobMatchResult calculateMatch(
            String cvText,
            Set<String> cvSkills,
            Double cvLat,
            Double cvLon,
            JobMatchingRequest request,
            JobPost post,
            List<String> jobSkills,
            JobPostNorm jobNorm
    ) {
        if (jobSkills == null) {
            return null;
        }

        List<String> matched = jobSkills.stream()
                .filter(name -> cvSkills.contains(name.strip().toLowerCase(Locale.ROOT))
                        || CvProfileParser.mentionsSkill(cvText, name))
                .toList();
        if (matched.isEmpty()) {
            return null;
        }

        double skillScore = (double) matched.size() / jobSkills.size();

        Double distanceKm = null;
        double locationScore = 0;
        double finalScore = skillScore; // an unknown distance earns no points

        if (cvLat != null && cvLon != null && jobNorm != null && jobNorm.getLat() != null && jobNorm.getLon() != null) {
            distanceKm = haversine(cvLat, cvLon, jobNorm.getLat(), jobNorm.getLon());
            if (request.getMaxDistanceKm() != null && distanceKm > request.getMaxDistanceKm()) {
                return null;
            }
            locationScore =
                    distanceKm <= 5 ? 1.0 :
                            distanceKm <= 15 ? 0.7 :
                                    distanceKm <= 30 ? 0.4 : 0.1;
            finalScore = 0.7 * skillScore + 0.3 * locationScore;
        }

        if (finalScore < 0.2) {
            return null;
        }

        return JobMatchResult.builder()
                .internshipPostId(post.getId())
                .companyId(post.getCompanyId())
                .score(round(finalScore))
                .skillScore(round(skillScore))
                .matchedSkills(matched)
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
