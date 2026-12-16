package com.backend.itjob.matching.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.backend.itjob.cv.entity.CV;
import com.backend.itjob.cv.entity.CvNorm;
import com.backend.itjob.cv.mapper.db.CVDbMapper;
import com.backend.itjob.cv.mapper.db.CvNormDbMapper;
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
        if (cvSkills.isEmpty()) {
            cvSkills.addAll(extractFallbackCvSkills(userId, cv));
        }
        if (cvSkills.isEmpty()) {
            return Collections.emptyList();
        }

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

        List<Long> missingNormJobIds = postMap.keySet().stream()
                .filter(jid -> !normByJobId.containsKey(jid)
                        || normByJobId.get(jid).getSkillsNorm() == null
                        || normByJobId.get(jid).getSkillsNorm().isEmpty())
                .toList();
        if (!missingNormJobIds.isEmpty()) {
            populateTransientNormsFromJobSkills(missingNormJobIds, normByJobId);
        }

        return normByJobId.values().stream()
                .map(norm -> calculateMatch(cvSkills, cvLat, cvLon, request, postMap.get(norm.getJobId()), norm))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(JobMatchResult::getScore).reversed())
                .collect(Collectors.toList());
    }

    private Set<String> extractFallbackCvSkills(Long userId, CV cv) {
        Set<String> out = new LinkedHashSet<>();
        String hay = StringUtils.defaultString(StringUtils.firstNonBlank(cv.getRawText(), cv.getContentJson()))
                .toLowerCase(Locale.ROOT);
        List<Skill> catalog = skillDbMapper.selectList(new LambdaQueryWrapper<Skill>().eq(Skill::getIsActive, true));
        if (catalog != null && !hay.isBlank()) {
            for (Skill sk : catalog) {
                if (StringUtils.isNotBlank(sk.getName())) {
                    String needle = sk.getName().strip().toLowerCase(Locale.ROOT);
                    if (!needle.isEmpty() && hay.contains(needle)) {
                        out.add(needle);
                    }
                }
            }
        }
        try {
            List<CandidateSkillResponse> cSkills = candidateSkillService.getAllByCandidate(userId);
            if (cSkills != null) {
                cSkills.stream()
                        .map(CandidateSkillResponse::getSkillName)
                        .filter(StringUtils::isNotBlank)
                        .map(s -> s.strip().toLowerCase(Locale.ROOT))
                        .forEach(out::add);
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private void populateTransientNormsFromJobSkills(List<Long> jobIds, Map<Long, JobPostNorm> normByJobId) {
        List<JobSkill> jsList = jobSkillDbMapper.selectList(
                new LambdaQueryWrapper<JobSkill>().in(JobSkill::getJobId, jobIds)
        );
        if (jsList == null || jsList.isEmpty()) return;
        List<Long> sids = jsList.stream().map(JobSkill::getSkillId).filter(Objects::nonNull).distinct().toList();
        if (sids.isEmpty()) return;
        Map<Long, String> skillNames = skillDbMapper.selectBatchIds(sids).stream()
                .filter(s -> s.getId() != null && StringUtils.isNotBlank(s.getName()))
                .collect(Collectors.toMap(Skill::getId, s -> s.getName().strip().toLowerCase(Locale.ROOT), (a, b) -> a));
        jsList.stream().collect(Collectors.groupingBy(JobSkill::getJobId)).forEach((jid, list) -> {
            List<String> names = list.stream()
                    .map(js -> skillNames.get(js.getSkillId()))
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
            if (!names.isEmpty()) {
                JobPostNorm norm = normByJobId.computeIfAbsent(jid, id -> JobPostNorm.builder().jobId(id).build());
                norm.setSkillsNorm(names);
            }
        });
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

        Set<String> jobSkills = jobNorm.getSkillsNorm().stream()
                .filter(StringUtils::isNotBlank)
                .map(s -> s.strip().toLowerCase(Locale.ROOT))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (jobSkills.isEmpty()) {
            return null;
        }
        Set<String> matched = new LinkedHashSet<>(cvSkills);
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
