package com.backend.itjob.job.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.backend.itjob.application.mapper.db.ApplicationDbMapper;
import com.backend.itjob.common.core.base.BaseMappedFieldFilter;
import com.backend.itjob.common.core.enums.FilterOpEnum;
import com.backend.itjob.common.core.enums.SortDirectionEnum;
import com.backend.itjob.common.core.utils.PropertyColumnUtil;
import com.backend.itjob.common.core.utils.QueryFilterUtils;
import com.backend.itjob.job.dto.request.JobPostFieldFilter;
import com.backend.itjob.job.dto.request.JobPostPageRequest;
import com.backend.itjob.job.dto.request.GroupMappedJobPostFieldFilter;
import com.backend.itjob.job.dto.request.MappedJobPostFieldFilter;
import com.backend.itjob.job.dto.request.MappedJobPostQuery;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.backend.itjob.application.matching.MatchJobProducer;
import com.backend.itjob.common.client.AiNlpClient;
import com.backend.itjob.common.storage.S3FileStorageService;
import com.backend.itjob.profile.dto.response.CompanyBasicResponse;
import com.backend.itjob.profile.entity.Company;
import com.backend.itjob.profile.service.CompanyService;
import com.backend.itjob.profile.service.EmployerService;
import com.backend.itjob.job.service.SkillService;
import com.backend.itjob.job.dto.request.JobPostRequest;
import com.backend.itjob.job.dto.request.JobPostUpdateRequest;
import com.backend.itjob.job.dto.request.JobSkillRequest;
import com.backend.itjob.job.dto.request.ProcessPostRequest;
import com.backend.itjob.job.dto.response.JobPostResponse;
import com.backend.itjob.job.dto.response.JobPostSummaryResponse;
import com.backend.itjob.job.dto.response.JobSkillResponse;
import com.backend.itjob.job.dto.response.ListDataRes;
import com.backend.itjob.job.dto.response.ProcessPostResponse;
import com.backend.itjob.job.dto.response.SkillResponse;
import com.backend.itjob.job.entity.JobPost;
import com.backend.itjob.job.entity.JobPostNorm;
import com.backend.itjob.job.entity.JobSkill;
import com.backend.itjob.job.entity.Skill;
import com.backend.itjob.job.enums.ErrorCode;
import com.backend.itjob.job.enums.PostStatus;
import org.apache.commons.lang3.StringUtils;
import com.backend.itjob.job.enums.WorkMode;
import com.backend.itjob.job.exception.AppException;
import com.backend.itjob.job.mapper.db.JobPostDbMapper;
import com.backend.itjob.job.mapper.db.JobPostNormDbMapper;
import com.backend.itjob.job.dto.response.JobFilterOptionsResponse;
import com.backend.itjob.job.entity.Industry;
import com.backend.itjob.job.mapper.db.IndustryDbMapper;
import com.backend.itjob.job.mapper.db.JobSkillDbMapper;
import com.backend.itjob.job.mapper.db.SkillDbMapper;
import com.backend.itjob.job.service.JobPostService;
import com.backend.itjob.profile.mapper.db.CompanyDbMapper;
import com.backend.itjob.auth.entity.UserAccount;
import com.backend.itjob.auth.mapper.db.UserAccountMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobPostServiceImpl extends ServiceImpl<JobPostDbMapper, JobPost> implements JobPostService {

    private final JobPostDbMapper jobPostDbMapper;
    private final JobPostNormDbMapper jobPostNormDbMapper;
    private final JobSkillDbMapper jobSkillDbMapper;
    private final SkillDbMapper skillDbMapper;
    private final IndustryDbMapper industryDbMapper;
    private final ApplicationDbMapper applicationDbMapper;
    private final CompanyDbMapper companyDbMapper;
    private final UserAccountMapper userAccountMapper;
    private final EmployerService employerService;
    private final CompanyService companyService;
    private final SkillService skillService;
    private final AiNlpClient aiNlpClient;
    private final S3FileStorageService s3FileStorageService;
    private final MatchJobProducer matchJobProducer;
    private final ObjectMapper objectMapper;

    private void populateSkills(JobPost post) {
        if (post == null || post.getId() == null) return;
        List<JobSkill> skills = jobSkillDbMapper.selectList(
                new LambdaQueryWrapper<JobSkill>().eq(JobSkill::getJobId, post.getId())
        );
        post.setJobSkills(skills != null ? skills : Collections.emptyList());
    }

    private JobPostResponse toJobPostResponse(JobPost post) {
        if (post == null) return null;
        JobPostResponse response = new JobPostResponse();
        BeanUtils.copyProperties(post, response);
        if (post.getJobSkills() != null) {
            List<JobSkillResponse> skillResponses = post.getJobSkills().stream().map(js -> {
                JobSkillResponse jsRes = new JobSkillResponse();
                BeanUtils.copyProperties(js, jsRes);
                return jsRes;
            }).collect(Collectors.toList());
            response.setSkills(skillResponses);
        } else {
            response.setSkills(Collections.emptyList());
        }
        return response;
    }

    private JobPostSummaryResponse toJobPostSummaryResponse(JobPost post) {
        if (post == null) return null;
        JobPostSummaryResponse response = new JobPostSummaryResponse();
        BeanUtils.copyProperties(post, response);
        return response;
    }

    private List<JobPostSummaryResponse> toJobPostSummaryResponseList(List<JobPost> posts) {
        if (posts == null || posts.isEmpty()) return Collections.emptyList();
        return posts.stream().map(this::toJobPostSummaryResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public JobPostResponse getPostDetailForAdmin(Long id) {
        Objects.requireNonNull(id, "Post ID must not be null");
        JobPost post = jobPostDbMapper.selectById(id);
        if (post == null) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }

        populateSkills(post);
        JobPostResponse response = toJobPostResponse(post);
        fillSkillNames(response.getSkills());
        Industry industry = post.getIndustryId() == null ? null : industryDbMapper.selectById(post.getIndustryId());
        response.setIndustryName(industry == null ? null : industry.getName());
        UserAccount poster = post.getPostedBy() == null ? null : userAccountMapper.selectById(post.getPostedBy());
        response.setPostedByEmail(poster == null ? null : poster.getEmail());

        return response;
    }

    @Override
    @PreAuthorize("hasRole('EMPLOYER')")
    @Transactional(rollbackFor = Exception.class)
    public JobPostResponse createPost(Long employerUserId, JobPostRequest request) {
        Objects.requireNonNull(employerUserId, "Employer User ID must not be null");
        Objects.requireNonNull(request, "Request must not be null");
        log.info("Creating job post by employer={}", employerUserId);

        JobPost post = new JobPost();
        BeanUtils.copyProperties(request, post, nullProperties(request)); // nulls would fail on primitive fields
        applyPayAndDeadline(post);
        post.setId(null);
        post.setPostedBy(employerUserId);
        post.setCreatedAt(Instant.now());
        post.setUpdatedAt(Instant.now());

        // Gọi candidate-service lấy companyId của employer
        Long companyId = resolveCompanyIdOrThrow(employerUserId);
        post.setCompanyId(companyId);

        jobPostDbMapper.insert(post);

        // Validate and save job skills
        List<JobSkill> jobSkills = new ArrayList<>();

        if (request.getSkills() != null) {
            for (JobSkillRequest skillRequest : request.getSkills()) {
                if (skillRequest.getSkillId() == null) {
                    throw new AppException(ErrorCode.SKILL_ID_REQUIRED);
                }

                Long skillId;
                try {
                    skillId = Long.valueOf(skillRequest.getSkillId());
                } catch (Exception e) {
                    throw new AppException(ErrorCode.INVALID_UUID);
                }

                Skill skill = skillService.getById(skillId);
                if (skill == null) {
                    throw new AppException(ErrorCode.SKILL_NOT_FOUND);
                }

                JobSkill jobSkill = new JobSkill();
                jobSkill.setSkillId(skillId);
                jobSkill.setJobId(post.getId());
                jobSkill.setImportanceLevel(skillRequest.getImportanceLevel());
                jobSkill.setNote(skillRequest.getNote());

                jobSkillDbMapper.insert(jobSkill);
                jobSkills.add(jobSkill);
            }
        }

        post.setJobSkills(jobSkills);
        publish(post); // saved by the updateById calls below

        try {
            ProcessPostRequest nlpReq = buildProcessPostRequest(post, request);
            ProcessPostResponse nlpRes = aiNlpClient.processJob(nlpReq);
            applyNlpResultToPost(post, nlpRes);

            if (post.getJobPostNorm() != null) {
                upsertJobNorm(post.getJobPostNorm());
            }

            jobPostDbMapper.updateById(post);

        } catch (Exception ex) {
            log.warn("NLP service unavailable for job post id={}, applying catalog skill fallback: {}", post.getId(), ex.getMessage());
            upsertFallbackJobNorm(post);
            post.setNlpStatus("FALLBACK");
            post.setNlpError(ex.getMessage());
            jobPostDbMapper.updateById(post);
        }

        JobPostResponse response = toJobPostResponse(post);
        fillSkillNames(response.getSkills());
        return response;
    }

    @Override
    @PreAuthorize("hasRole('EMPLOYER')")
    @Transactional(rollbackFor = Exception.class)
    public JobPostResponse updatePost(Long employerUserId, Long postId, JobPostUpdateRequest request) {
        Objects.requireNonNull(employerUserId, "Employer User ID must not be null");
        Objects.requireNonNull(postId, "Post ID must not be null");
        Objects.requireNonNull(request, "Request must not be null");
        log.info("Updating job post id={} by employer={}", postId, employerUserId);

        JobPost post = jobPostDbMapper.selectOne(
                new LambdaQueryWrapper<JobPost>()
                        .eq(JobPost::getId, postId)
                        .eq(JobPost::getPostedBy, employerUserId)
        );

        if (post == null) {
            throw new AppException(ErrorCode.POST_NOT_FOUND_OR_FORBIDDEN);
        }

        if (post.getStatus().equals(PostStatus.EXPIRED)) {
            throw new AppException(ErrorCode.POST_EXPIRED);
        }

        BeanUtils.copyProperties(request, post, nullProperties(request));
        applyPayAndDeadline(post);
        post.setUpdatedAt(Instant.now());

        List<JobSkill> newSkills = new ArrayList<>();

        if (request.getSkills() != null) {
            // Xóa trong DB
            jobSkillDbMapper.delete(
                    new LambdaQueryWrapper<JobSkill>().eq(JobSkill::getJobId, post.getId())
            );

            for (JobSkillRequest skillRequest : request.getSkills()) {
                if (skillRequest.getSkillId() == null) {
                    throw new AppException(ErrorCode.SKILL_ID_REQUIRED);
                }

                Long skillId;
                try {
                    skillId = Long.valueOf(skillRequest.getSkillId());
                } catch (Exception e) {
                    throw new AppException(ErrorCode.INVALID_UUID);
                }

                Skill skill = skillService.getById(skillId);
                if (skill == null) {
                    throw new AppException(ErrorCode.SKILL_NOT_FOUND);
                }

                JobSkill jobSkill = new JobSkill();
                jobSkill.setSkillId(skillId);
                jobSkill.setJobId(post.getId());
                jobSkill.setImportanceLevel(skillRequest.getImportanceLevel());
                jobSkill.setNote(skillRequest.getNote());

                jobSkillDbMapper.insert(jobSkill);
                newSkills.add(jobSkill);
            }
            post.setJobSkills(newSkills);
        }

        // New text = new JD: applications scored against the old text are re-scored once the post is shown.
        // A post an admin took down stays down: editing it must not republish it.
        if (post.getStatus() != PostStatus.HIDDEN && post.getStatus() != PostStatus.REJECTED) {
            publish(post);
        }
        jobPostDbMapper.updateById(post);
        upsertFallbackJobNorm(post);

        JobPostResponse response = toJobPostResponse(post);
        fillSkillNames(response.getSkills());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public JobPostResponse getEmployerPostDetail(Long employerUserId, Long postId) {
        Objects.requireNonNull(employerUserId, "Employer User ID must not be null");
        Objects.requireNonNull(postId, "Post ID must not be null");

        JobPost post = jobPostDbMapper.selectById(postId);
        if (post == null) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }

        if (!post.getPostedBy().equals(employerUserId)) {
            throw new AppException(ErrorCode.FORBIDDEN, "Bạn không có quyền xem bài đăng này");
        }
        populateSkills(post);
        return toJobPostResponse(post);
    }

    @Override
    @Transactional(readOnly = true)
    public JobPostResponse getPostDetail(Long postId) {
        Objects.requireNonNull(postId, "Post ID must not be null");
        JobPost post = jobPostDbMapper.selectOne(
                new LambdaQueryWrapper<JobPost>()
                        .eq(JobPost::getId, postId)
                        .eq(JobPost::getStatus, PostStatus.ACTIVE)
        );

        if (post == null) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }

        if (post.getExpiredAt() == null || !post.getExpiredAt().isAfter(Instant.now())) {
            throw new AppException(ErrorCode.POST_EXPIRED);
        }

        populateSkills(post);
        JobPostResponse response = toJobPostResponse(post);
        fillSkillNames(response.getSkills());

        return response;
    }

    @Override
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    @Transactional(rollbackFor = Exception.class)
    public void hidePost(Long employerUserId, Long postId) {
        Objects.requireNonNull(postId, "Post ID must not be null");
        log.info("Toggling hide post id={} by user={}", postId, employerUserId);

        JobPost post = jobPostDbMapper.selectById(postId);
        if (post == null) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }

        if (!callerIsAdmin() && !employerUserId.equals(post.getPostedBy())) {
            throw new AppException(ErrorCode.POST_NOT_FOUND_OR_FORBIDDEN);
        }

        if (post.getStatus() == PostStatus.REJECTED) {
            throw new AppException(ErrorCode.POST_REMOVED_BY_ADMIN);
        }
        if (post.getStatus() == PostStatus.ACTIVE) {
            post.setStatus(PostStatus.HIDDEN);
        } else if (post.getStatus() == PostStatus.HIDDEN) {
            publish(post);
        } else if (post.getStatus() == PostStatus.PENDING) {
            post.setStatus(PostStatus.HIDDEN);
        }
        jobPostDbMapper.updateById(post);
    }

    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");

    /** A negotiable post has no figures; the deadline sets when the post expires (end of that day). */
    private static void applyPayAndDeadline(JobPost post) {
        if (post.isSalaryNegotiable()) {
            post.setMinSalary(null);
            post.setMaxSalary(null);
        } else if (post.getMinSalary() != null && post.getMaxSalary() != null
                && post.getMaxSalary().compareTo(post.getMinSalary()) < 0) {
            throw new AppException(ErrorCode.INVALID_SALARY_RANGE);
        }
        if (post.getDeadline() != null) {
            post.setExpiredAt(post.getDeadline().plusDays(1).atStartOfDay(VIETNAM).toInstant());
        }
    }

    /** No moderation: a saved post is live at once; applications scored against an older text of it are re-scored. */
    private void publish(JobPost post) {
        post.setStatus(PostStatus.ACTIVE);
        if (post.getExpiredAt() == null) {
            post.setExpiredAt(Instant.now().plus(Duration.ofDays(30)));
        }
        matchJobProducer.enqueueJdAfterCommit(post.getId());
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(rollbackFor = Exception.class)
    public JobPostResponse approvePost(Long postId, Long adminId) {
        Objects.requireNonNull(postId, "Post ID must not be null");
        log.info("Approving post id={} by admin={}", postId, adminId);

        JobPost post = jobPostDbMapper.selectById(postId);
        if (post == null) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }

        // Restores a post an admin took down (or one left PENDING from before moderation was dropped).
        if (post.getStatus() != PostStatus.PENDING && post.getStatus() != PostStatus.REJECTED) {
            throw new AppException(ErrorCode.INVALID_POST_STATUS);
        }

        post.setUpdatedAt(Instant.now());
        post.setRemovedReason(null);
        publish(post);
        jobPostDbMapper.updateById(post);
        populateSkills(post);
        return toJobPostResponse(post);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(rollbackFor = Exception.class)
    public void rejectPost(Long postId, String reason) {
        Objects.requireNonNull(postId, "Post ID must not be null");
        log.info("Admin taking down post id={}", postId);

        JobPost post = jobPostDbMapper.selectById(postId);
        if (post == null) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }

        if (post.getStatus() == PostStatus.REJECTED) {
            throw new AppException(ErrorCode.INVALID_POST_STATUS);
        }

        post.setStatus(PostStatus.REJECTED);
        post.setRemovedReason(reason.trim());
        post.setUpdatedAt(Instant.now());
        jobPostDbMapper.updateById(post);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<JobPostSummaryResponse> getPendingPosts() {
        List<JobPost> pendingPosts = jobPostDbMapper.selectList(
                new LambdaQueryWrapper<JobPost>()
                        .eq(JobPost::getStatus, PostStatus.PENDING)
                        .orderByDesc(JobPost::getCreatedAt)
        );
        return toJobPostSummaryResponseList(pendingPosts);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<JobPostSummaryResponse> getRejectedAndHiddenPosts() {
        List<JobPost> hidden = jobPostDbMapper.selectList(
                new LambdaQueryWrapper<JobPost>()
                        .eq(JobPost::getStatus, PostStatus.HIDDEN)
                        .orderByDesc(JobPost::getCreatedAt)
        );
        List<JobPost> rejected = jobPostDbMapper.selectList(
                new LambdaQueryWrapper<JobPost>()
                        .eq(JobPost::getStatus, PostStatus.REJECTED)
                        .orderByDesc(JobPost::getCreatedAt)
        );

        List<JobPost> combined = Stream.concat(
                (hidden != null ? hidden.stream() : Stream.empty()),
                (rejected != null ? rejected.stream() : Stream.empty())
        ).sorted(Comparator.comparing(JobPost::getCreatedAt).reversed())
         .collect(Collectors.toList());

        return toJobPostSummaryResponseList(combined);
    }

    @Override
    @Transactional(readOnly = true)
    public ListDataRes<JobPostSummaryResponse> getJobPostPage(JobPostPageRequest request) {
        if (request == null) {
            request = new JobPostPageRequest();
        }

        MappedJobPostQuery query = buildMappedJobPostQuery(request);

        Page<JobPost> mpPage = new Page<>(query.getPageIndex(), query.getPageSize());

        List<JobPost> posts = jobPostDbMapper.getJobPostPage(mpPage, query);

        List<JobPostSummaryResponse> summaries = posts.stream()
                .map(this::toJobPostSummaryResponse)
                .collect(Collectors.toList());

        fillCompanyNames(posts, summaries);

        return new ListDataRes<>(summaries, mpPage);
    }

    private MappedJobPostQuery buildMappedJobPostQuery(JobPostPageRequest request) {
        boolean[] hasExplicitStatusHolder = new boolean[]{false};
        List<GroupMappedJobPostFieldFilter> mappedGroups = mapGroupFilters(request.getPostFieldFilter(), hasExplicitStatusHolder);

        MappedJobPostQuery query = new MappedJobPostQuery();
        query.setPageIndex(request.getPageIndex());
        query.setPageSize(request.getPageSize());
        query.setKeyword(request.getKeyword() != null ? request.getKeyword().trim() : null);
        query.setLevel(request.getLevel());
        query.setSkillId(request.getSkillId());
        query.setCompanyId(request.getCompanyId());
        query.setPostIds(request.getPostIds());
        query.setMinSalary(request.getMinSalary());
        query.setMaxSalary(request.getMaxSalary());
        query.setSalaryNegotiable(request.getSalaryNegotiable());
        query.setIndustryId(request.getIndustryId());
        query.setIndustry(StringUtils.trimToNull(request.getIndustry()));
        query.setFilters(mappedGroups);
        query.setHaveFilter(!mappedGroups.isEmpty());
        // An explicit status filter lifts the "ACTIVE and not expired" guard, so only admins may use it;
        // everyone else (incl. anonymous callers of the public search) always sees live posts only.
        query.setHasExplicitStatus(hasExplicitStatusHolder[0] && callerIsAdmin());

        if (request.getSortBy() != null && !request.getSortBy().isBlank()) {
            String sortCol = PropertyColumnUtil.getColumn(JobPost.class, request.getSortBy().trim());
            if (sortCol == null && request.getSortBy().trim().matches("^[a-zA-Z0-9_]+$")) {
                sortCol = request.getSortBy().trim();
            }
            if (sortCol != null) {
                query.setSortBy("t0." + sortCol);
                query.setSortDirection(request.getSortDirection() != null ? request.getSortDirection().getDisplayName() : "DESC");
            }
        }

        return query;
    }

    private static String[] nullProperties(Object source) {
        org.springframework.beans.BeanWrapper wrapper = new org.springframework.beans.BeanWrapperImpl(source);
        return java.util.Arrays.stream(wrapper.getPropertyDescriptors())
                .map(java.beans.PropertyDescriptor::getName)
                .filter(name -> wrapper.isReadableProperty(name) && wrapper.getPropertyValue(name) == null)
                .toArray(String[]::new);
    }

    private boolean callerIsAdmin() {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream().anyMatch(a ->
                a.getAuthority().equals("ROLE_ADMIN"));
    }

    private List<GroupMappedJobPostFieldFilter> mapGroupFilters(List<List<JobPostFieldFilter>> rawGroups, boolean[] hasExplicitStatusHolder) {
        if (rawGroups == null || rawGroups.isEmpty()) {
            return Collections.emptyList();
        }

        List<GroupMappedJobPostFieldFilter> mappedGroups = new ArrayList<>();
        for (List<JobPostFieldFilter> orGroup : rawGroups) {
            if (orGroup == null || orGroup.isEmpty()) continue;

            List<MappedJobPostFieldFilter> andFilters = new ArrayList<>();
            for (JobPostFieldFilter filter : orGroup) {
                MappedJobPostFieldFilter mapped = mapFieldFilter(filter, hasExplicitStatusHolder);
                if (mapped != null) {
                    andFilters.add(mapped);
                }
            }

            if (!andFilters.isEmpty()) {
                GroupMappedJobPostFieldFilter group = new GroupMappedJobPostFieldFilter();
                group.setFilters(andFilters);
                mappedGroups.add(group);
            }
        }
        return mappedGroups;
    }

    private MappedJobPostFieldFilter mapFieldFilter(JobPostFieldFilter filter, boolean[] hasExplicitStatusHolder) {
        if (filter == null || filter.getField() == null || filter.getField().isBlank()
                || filter.getValue() == null || filter.getValue().isBlank()) {
            return null;
        }

        String fieldName = filter.getField().trim();
        if ("status".equalsIgnoreCase(fieldName)) {
            hasExplicitStatusHolder[0] = true;
        }

        String col = PropertyColumnUtil.getColumn(JobPost.class, fieldName);
        if (col == null || col.isBlank()) {
            if (fieldName.matches("^[a-zA-Z0-9_]+$")) {
                col = fieldName;
            } else {
                return null;
            }
        }

        FilterOpEnum op = (filter.getOp() != null) ? filter.getOp() : FilterOpEnum.EQUAL;
        String val = filter.getValue().trim();

        MappedJobPostFieldFilter r = new MappedJobPostFieldFilter();
        r.setAlias("t0.");
        r.setField(col);
        String sqlOp = op.getSqlOp();
        if (op == FilterOpEnum.CONTAINS) {
            sqlOp = "ilike";
        } else if (op == FilterOpEnum.DO_NOT_CONTAIN) {
            sqlOp = "not ilike";
        }
        r.setOp(" " + sqlOp + " ");

        if (op == FilterOpEnum.CONTAINS || op == FilterOpEnum.DO_NOT_CONTAIN) {
            if (!val.startsWith("%") && !val.endsWith("%")) {
                val = "%" + val + "%";
            }
            r.setValue(val);
            r.setListValue(false);
        } else if (op == FilterOpEnum.IN || op == FilterOpEnum.NOT_IN) {
            String[] tokens = val.replace("[", "").replace("]", "").split(",");
            List<Object> elList = new ArrayList<>();
            for (String t : tokens) {
                String trimmed = t.trim().replace("\"", "").replace("'", "");
                if (!trimmed.isEmpty()) {
                    elList.add(coerceColumnValue(col, trimmed));
                }
            }
            r.setValue(elList);
            r.setListValue(true);
        } else if ("created_at".equals(col)) {
            // The filter sends a day (yyyy-MM-dd); "up to" includes that whole day, Vietnam time.
            java.time.LocalDate day = java.time.LocalDate.parse(val);
            boolean upTo = op == FilterOpEnum.AT_BEST;
            r.setOp(upTo ? " < " : r.getOp());
            r.setValue((upTo ? day.plusDays(1) : day).atStartOfDay(VIETNAM).toOffsetDateTime());
            r.setListValue(false);
        } else {
            r.setValue(coerceColumnValue(col, val));
            r.setListValue(false);
        }

        return r;
    }

    private static void applyFilter(LambdaQueryWrapper<JobPost> wrapper, BaseMappedFieldFilter filter) {
        Object[] values = filter.isListValue() ? ((List<?>) filter.getValue()).toArray() : new Object[]{filter.getValue()};
        String marks = java.util.stream.IntStream.range(0, values.length).mapToObj(i -> "{" + i + "}").collect(Collectors.joining(","));
        wrapper.apply(filter.getField() + filter.getOp() + (filter.isListValue() ? "(" + marks + ")" : marks), values);
    }

    private Object coerceColumnValue(String col, String val) {
        if (col == null || val == null) return val;
        try {
            return switch (col) {
                case "min_salary", "max_salary" -> new java.math.BigDecimal(val);
                case "id", "industry_id", "company_id", "category_id", "posted_by", "vacancies", "application_count" -> Long.valueOf(val);
                case "salary_negotiable", "is_remote" -> Boolean.valueOf(val);
                case "deadline" -> java.time.LocalDate.parse(val);
                default -> val;
            };
        } catch (Exception e) {
            return val;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<JobPostSummaryResponse> searchPosts(
            String keyword, String workMode,
            Long skillId, Long companyId,
            String location, String level, Pageable pageable
    ) {
        return searchPosts(keyword, workMode, skillId, companyId, location, level, null, null, null, null, null, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<JobPostSummaryResponse> searchPosts(
            String keyword, String workMode,
            Long skillId, Long companyId,
            String location, String level,
            Long minSalary, Long maxSalary, Boolean salaryNegotiable, String industry, Long industryId,
            Pageable pageable
    ) {
        JobPostPageRequest request = new JobPostPageRequest();
        request.setPageIndex(pageable.getPageNumber() + 1);
        request.setPageSize(pageable.getPageSize());
        request.setKeyword(keyword);
        request.setSkillId(skillId);
        request.setCompanyId(companyId);
        request.setMinSalary(minSalary);
        request.setMaxSalary(maxSalary);
        request.setSalaryNegotiable(salaryNegotiable);
        request.setIndustryId(industryId);
        request.setIndustry(StringUtils.trimToNull(industry));

        List<JobPostFieldFilter> andFilters = new ArrayList<>();
        if (workMode != null && !workMode.isBlank() && !"ALL".equalsIgnoreCase(workMode)) {
            andFilters.add(new JobPostFieldFilter("workMode", FilterOpEnum.EQUAL, workMode.toUpperCase()));
        }
        if (location != null && !location.isBlank()) {
            andFilters.add(new JobPostFieldFilter("location", FilterOpEnum.CONTAINS, location.trim()));
        }
        if (!andFilters.isEmpty()) {
            request.setPostFieldFilter(List.of(andFilters));
        }

        request.setLevel(StringUtils.trimToNull(level));
        ListDataRes<JobPostSummaryResponse> res = getJobPostPage(request);
        return new PageImpl<>(res.getList(), pageable, res.getTotal());
    }

    @Override
    @Transactional(readOnly = true)
    public JobFilterOptionsResponse getFilterOptions() {
        Instant now = Instant.now();
        List<JobPost> activeJobs = jobPostDbMapper.selectList(
                new LambdaQueryWrapper<JobPost>()
                        .eq(JobPost::getStatus, PostStatus.ACTIVE)
                        .and(w -> w.isNull(JobPost::getExpiredAt).or().gt(JobPost::getExpiredAt, now))
        );

        // 1. Industries with active job counts & distinct positions
        List<Industry> allIndustries = industryDbMapper.selectList(
                new LambdaQueryWrapper<Industry>().orderByAsc(Industry::getName)
        );
        Map<Long, Long> industryCounts = new HashMap<>();
        Map<Long, LinkedHashSet<String>> industryPositions = new HashMap<>();
        for (JobPost job : activeJobs) {
            if (job.getIndustryId() != null) {
                industryCounts.merge(job.getIndustryId(), 1L, Long::sum);
                String pos = StringUtils.isNotBlank(job.getPosition()) ? job.getPosition().trim() : StringUtils.trimToNull(job.getTitle());
                if (pos != null) {
                    industryPositions.computeIfAbsent(job.getIndustryId(), k -> new LinkedHashSet<>()).add(pos);
                }
            }
        }
        List<JobFilterOptionsResponse.IndustryOption> industryOptions = allIndustries.stream()
                .map(ind -> JobFilterOptionsResponse.IndustryOption.builder()
                        .id(ind.getId())
                        .name(ind.getName())
                        .count(industryCounts.getOrDefault(ind.getId(), 0L))
                        .positions(industryPositions.getOrDefault(ind.getId(), new LinkedHashSet<>()).stream().limit(8).toList())
                        .build())
                .sorted(Comparator.comparingLong(JobFilterOptionsResponse.IndustryOption::getCount).reversed()
                        .thenComparing(JobFilterOptionsResponse.IndustryOption::getName, Comparator.nullsLast(String::compareToIgnoreCase)))
                .toList();

        // 2. Locations
        Map<String, Long> locationCounts = new LinkedHashMap<>();
        for (JobPost job : activeJobs) {
            if (StringUtils.isNotBlank(job.getLocation())) {
                String loc = job.getLocation().trim();
                locationCounts.merge(loc, 1L, Long::sum);
            }
        }
        List<JobFilterOptionsResponse.OptionCount> locationOptions = locationCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .map(e -> JobFilterOptionsResponse.OptionCount.builder()
                        .value(e.getKey()).label(e.getKey()).count(e.getValue()).build())
                .toList();

        // 3. Levels
        Map<String, Long> levelCounts = new LinkedHashMap<>();
        for (JobPost job : activeJobs) {
            if (StringUtils.isNotBlank(job.getLevel())) {
                String lvl = job.getLevel().trim();
                levelCounts.merge(lvl, 1L, Long::sum);
            }
        }
        List<JobFilterOptionsResponse.OptionCount> levelOptions = levelCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .map(e -> JobFilterOptionsResponse.OptionCount.builder()
                        .value(e.getKey()).label(e.getKey()).count(e.getValue()).build())
                .toList();

        // 4. Work modes
        Map<String, String> modeLabels = Map.of(
                "ONSITE", "Tại văn phòng (On-site)",
                "HYBRID", "Linh hoạt (Hybrid)",
                "REMOTE", "Từ xa (Remote)"
        );
        Map<String, Long> workModeCounts = new LinkedHashMap<>();
        for (JobPost job : activeJobs) {
            if (job.getWorkMode() != null) {
                workModeCounts.merge(job.getWorkMode().name(), 1L, Long::sum);
            }
        }
        List<JobFilterOptionsResponse.OptionCount> workModeOptions = List.of("ONSITE", "HYBRID", "REMOTE").stream()
                .map(code -> JobFilterOptionsResponse.OptionCount.builder()
                        .value(code)
                        .label(modeLabels.getOrDefault(code, code))
                        .count(workModeCounts.getOrDefault(code, 0L))
                        .build())
                .toList();

        // 5. Skills linked to active jobs
        List<Long> activeJobIds = activeJobs.stream().map(JobPost::getId).toList();
        Map<Long, Long> skillJobCounts = new HashMap<>();
        if (!activeJobIds.isEmpty()) {
            List<JobSkill> links = jobSkillDbMapper.selectList(
                    new LambdaQueryWrapper<JobSkill>().in(JobSkill::getJobId, activeJobIds)
            );
            for (JobSkill js : links) {
                if (js.getSkillId() != null) {
                    skillJobCounts.merge(js.getSkillId(), 1L, Long::sum);
                }
            }
        }
        List<Skill> allSkills = skillDbMapper.selectList(new LambdaQueryWrapper<Skill>().orderByAsc(Skill::getName));
        List<JobFilterOptionsResponse.SkillOption> skillOptions = allSkills.stream()
                .map(sk -> JobFilterOptionsResponse.SkillOption.builder()
                        .id(sk.getId())
                        .name(sk.getName())
                        .count(skillJobCounts.getOrDefault(sk.getId(), 0L))
                        .build())
                .sorted(Comparator.comparingLong(JobFilterOptionsResponse.SkillOption::getCount).reversed()
                        .thenComparing(JobFilterOptionsResponse.SkillOption::getName, Comparator.nullsLast(String::compareToIgnoreCase)))
                .toList();

        // 6. Companies with active jobs
        Map<Long, Long> companyCounts = new HashMap<>();
        for (JobPost job : activeJobs) {
            if (job.getCompanyId() != null) {
                companyCounts.merge(job.getCompanyId(), 1L, Long::sum);
            }
        }
        List<JobFilterOptionsResponse.CompanyOption> companyOptions = Collections.emptyList();
        if (!companyCounts.isEmpty()) {
            List<Company> companies = companyDbMapper.selectBatchIds(companyCounts.keySet());
            companyOptions = companies.stream()
                    .filter(Objects::nonNull)
                    .map(c -> JobFilterOptionsResponse.CompanyOption.builder()
                            .id(c.getId())
                            .name(c.getName())
                            .count(companyCounts.getOrDefault(c.getId(), 0L))
                            .build())
                    .sorted(Comparator.comparingLong(JobFilterOptionsResponse.CompanyOption::getCount).reversed()
                            .thenComparing(JobFilterOptionsResponse.CompanyOption::getName, Comparator.nullsLast(String::compareToIgnoreCase)))
                    .toList();
        }

        return JobFilterOptionsResponse.builder()
                .industries(industryOptions)
                .locations(locationOptions)
                .levels(levelOptions)
                .workModes(workModeOptions)
                .skills(skillOptions)
                .companies(companyOptions)
                .build();
    }

    private void fillCompanyNames(List<JobPost> posts, List<JobPostSummaryResponse> summaries) {
        if (posts == null || posts.isEmpty()) return;

        List<Long> companyIds = posts.stream()
                .map(JobPost::getCompanyId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (companyIds.isEmpty()) return;

        try {
            List<Company> companies = companyDbMapper.selectBatchIds(companyIds);
            if (companies == null) return;

            Map<Long, Company> map = companies.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toMap(Company::getId, c -> c, (a, b) -> a));

            for (int i = 0; i < posts.size(); i++) {
                Long cid = posts.get(i).getCompanyId();
                if (cid != null && map.containsKey(cid)) {
                    Company c = map.get(cid);
                    summaries.get(i).setCompanyId(cid);
                    summaries.get(i).setCompanyName(c.getName());
                    String rawLogo = c.getLogoUrl();
                    if (StringUtils.isNotBlank(rawLogo)) {
                        String resolved = rawLogo.startsWith("http://") || rawLogo.startsWith("https://")
                                ? rawLogo : s3FileStorageService.presignedUrl(rawLogo);
                        summaries.get(i).setCompanyLogo(resolved);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void fillSkillNames(List<JobSkillResponse> skills) {
        if (skills == null || skills.isEmpty()) return;
        List<Long> skillIds = skills.stream()
                .map(JobSkillResponse::getSkillId)
                .distinct()
                .collect(Collectors.toList());

        try {
            List<SkillResponse> skillList = skillService.getSkillsByIds(skillIds);
            if (skillList != null && !skillList.isEmpty()) {
                Map<Long, String> skillMap = skillList.stream()
                        .collect(Collectors.toMap(SkillResponse::getId, SkillResponse::getName, (a, b) -> a));

                for (JobSkillResponse js : skills) {
                    if (skillMap.containsKey(js.getSkillId())) {
                        js.setSkillName(skillMap.get(js.getSkillId()));
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error fetching batch skills: {}", e.getMessage());
        }
    }

    private ProcessPostRequest buildProcessPostRequest(JobPost post,
                                                       JobPostRequest originalReq) {

        return ProcessPostRequest.builder()
                .postId(post.getId().toString())
                .title(post.getTitle())
                .position(post.getPosition())
                .description(post.getDescription())
                .duration(post.getDuration())
                .location(post.getLocation())
                .workMode(
                        post.getWorkMode() != null
                                ? post.getWorkMode().name()
                                : null
                )
                .skills(originalReq.getSkills())
                .build();
    }

    private void applyNlpResultToPost(JobPost post,
                                      ProcessPostResponse res) throws JsonProcessingException {
        if (res == null) return;

        JobPostNorm norm = new JobPostNorm();
        norm.setJobId(post.getId());
        norm.setJobPost(post);

        if (res.getSkillsNorm() != null) {
            norm.setSkillsNorm(res.getSkillsNorm());
        }

        norm.setExperienceYearsMin(res.getExperienceYearsMin());
        norm.setExperienceYearsMax(res.getExperienceYearsMax());
        norm.setExperienceLevel(res.getExperienceLevel());

        norm.setEducationLevels(Collections.emptyList());
        norm.setMajors(Collections.emptyList());

        norm.setDomains(res.getDomains() != null ? res.getDomains() : Collections.emptyList());
        norm.setWorkModesNorm(res.getWorkModesNorm() != null ? res.getWorkModesNorm() : Collections.emptyList());
        norm.setLocationsNorm(res.getLocationsNorm() != null ? res.getLocationsNorm() : Collections.emptyList());

        norm.setDurationNormMonths(res.getDurationMonthsMin());

        norm.setLat(res.getLat());
        norm.setLon(res.getLon());

        norm.setModelVersion(res.getModelVersion());

        post.setJobPostNorm(norm);

        post.setNlpStatus("DONE");
        post.setNlpError(null);
        post.setProcessedAt(res.getProcessedAt());
    }

    private void upsertJobNorm(JobPostNorm norm) {
        if (norm == null || norm.getJobId() == null) return;
        JobPostNorm existing = jobPostNormDbMapper.selectOne(
                new LambdaQueryWrapper<JobPostNorm>().eq(JobPostNorm::getJobId, norm.getJobId())
        );
        if (existing == null) {
            jobPostNormDbMapper.insert(norm);
        } else {
            norm.setId(existing.getId());
            jobPostNormDbMapper.updateById(norm);
        }
    }

    /** Ensures Suggested Jobs (job_norms) works from catalog skills even when external NLP on port 8087 is offline. */
    private void upsertFallbackJobNorm(JobPost post) {
        if (post == null || post.getId() == null) return;
        try {
            List<JobSkill> jSkills = post.getJobSkills() != null ? post.getJobSkills()
                    : jobSkillDbMapper.selectList(new LambdaQueryWrapper<JobSkill>().eq(JobSkill::getJobId, post.getId()));
            List<Long> skillIds = jSkills == null ? Collections.emptyList()
                    : jSkills.stream().map(JobSkill::getSkillId).filter(Objects::nonNull).distinct().toList();
            List<String> skillNames = skillIds.isEmpty() ? Collections.emptyList()
                    : skillDbMapper.selectBatchIds(skillIds).stream()
                    .map(Skill::getName)
                    .filter(StringUtils::isNotBlank)
                    .map(s -> s.strip().toLowerCase(Locale.ROOT))
                    .distinct()
                    .toList();
            JobPostNorm norm = JobPostNorm.builder()
                    .jobId(post.getId())
                    .skillsNorm(skillNames)
                    .experienceLevel(post.getLevel())
                    .workModesNorm(post.getWorkMode() != null ? List.of(post.getWorkMode().name()) : Collections.emptyList())
                    .locationsNorm(StringUtils.isNotBlank(post.getLocation()) ? List.of(post.getLocation().strip()) : Collections.emptyList())
                    .modelVersion("catalog-fallback")
                    .processedAt(OffsetDateTime.now())
                    .build();
            upsertJobNorm(norm);
        } catch (Exception e) {
            log.warn("Could not upsert fallback job_norms for job {}: {}", post.getId(), e.getMessage());
        }
    }

    private Long resolveCompanyIdOrThrow(Long employerUserId) {
        try {
            Long companyId = employerService.getMyCompanyId(employerUserId);
            if (companyId == null) {
                throw new AppException(ErrorCode.EMPLOYER_HAS_NO_COMPANY);
            }
            return companyId;
        } catch (AppException e) {
            throw e;
        } catch (com.backend.itjob.profile.exception.AppException e) {
            throw new AppException(ErrorCode.EMPLOYER_HAS_NO_COMPANY);
        } catch (Exception e) {
            throw new AppException(ErrorCode.SERVICE_UNAVAILABLE);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<JobPostResponse> getMyPosts(Long employerUserId, PostStatus status, String keyword,
                                                                          List<List<JobPostFieldFilter>> filters, int page, int size) {
        Objects.requireNonNull(employerUserId, "Employer User ID must not be null");
        Page<JobPost> mpPage = new Page<>(page + 1, size);

        LambdaQueryWrapper<JobPost> wrapper = new LambdaQueryWrapper<JobPost>()
                .eq(JobPost::getPostedBy, employerUserId)
                .eq(status != null, JobPost::getStatus, status)
                .apply(StringUtils.isNotBlank(keyword), "(title ILIKE {0} OR position ILIKE {0})", "%" + StringUtils.trimToEmpty(keyword) + "%")
                .orderByDesc(JobPost::getCreatedAt);

        // Same OR-of-AND groups as getJobPostPage, always on top of "my own posts".
        List<GroupMappedJobPostFieldFilter> groups = mapGroupFilters(filters, new boolean[1]);
        wrapper.and(!groups.isEmpty(), any -> groups.forEach(group ->
                any.or(all -> group.getFilters().forEach(f -> applyFilter(all, f)))));

        jobPostDbMapper.selectPage(mpPage, wrapper);

        List<JobPostResponse> list = mpPage.getRecords().stream()
                .map(this::toJobPostResponse)
                .collect(Collectors.toList());

        return new PageImpl<>(list, PageRequest.of(page, size), mpPage.getTotal());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getAdminStats() {
        long totalJobs = jobPostDbMapper.selectCount(
                new LambdaQueryWrapper<JobPost>());
        long pendingJobs = jobPostDbMapper.selectCount(
                new LambdaQueryWrapper<JobPost>().eq(JobPost::getStatus, PostStatus.PENDING)
        );
        long activeJobs = jobPostDbMapper.selectCount(
                new LambdaQueryWrapper<JobPost>().eq(JobPost::getStatus, PostStatus.ACTIVE)
        );
        long hiddenJobs = jobPostDbMapper.selectCount(
                new LambdaQueryWrapper<JobPost>().eq(JobPost::getStatus, PostStatus.HIDDEN)
        );
        long rejectedJobs = jobPostDbMapper.selectCount(
                new LambdaQueryWrapper<JobPost>().eq(JobPost::getStatus, PostStatus.REJECTED)
        );
        long onsiteJobs = jobPostDbMapper.selectCount(
                new LambdaQueryWrapper<JobPost>().eq(JobPost::getWorkMode, WorkMode.ONSITE)
        );
        long hybridJobs = jobPostDbMapper.selectCount(
                new LambdaQueryWrapper<JobPost>().eq(JobPost::getWorkMode, WorkMode.HYBRID)
        );
        long remoteJobs = jobPostDbMapper.selectCount(
                new LambdaQueryWrapper<JobPost>().eq(JobPost::getWorkMode, WorkMode.REMOTE)
        );

        long totalApplications = applicationDbMapper.selectCount(null);
        long totalCompanies = companyDbMapper.selectCount(null);
        long totalSkills = skillDbMapper.selectCount(
                new LambdaQueryWrapper<Skill>().eq(Skill::getIsActive, true)
        );

        ZoneId zone = ZoneId.systemDefault();
        YearMonth currentMonth = YearMonth.now(zone);
        YearMonth startMonth = currentMonth.minusMonths(5);
        Instant startInstant = startMonth.atDay(1).atStartOfDay(zone).toInstant();

        List<JobPost> recentPosts = jobPostDbMapper.selectList(
                new LambdaQueryWrapper<JobPost>()
                        .select(JobPost::getCreatedAt)
                        .ge(JobPost::getCreatedAt, startInstant)
        );

        Map<YearMonth, Long> jobsByMonth = new LinkedHashMap<>();
        for (int i = 0; i < 6; i++) {
            jobsByMonth.put(startMonth.plusMonths(i), 0L);
        }
        if (recentPosts != null) {
            for (JobPost post : recentPosts) {
                if (post.getCreatedAt() == null) continue;
                YearMonth ym = YearMonth.from(post.getCreatedAt().atZone(zone));
                if (jobsByMonth.containsKey(ym)) {
                    jobsByMonth.put(ym, jobsByMonth.get(ym) + 1L);
                }
            }
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM/yyyy");
        List<Map<String, Object>> monthlyJobs = new ArrayList<>();
        for (Map.Entry<YearMonth, Long> entry : jobsByMonth.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("month", entry.getKey().format(fmt));
            item.put("count", entry.getValue());
            monthlyJobs.add(item);
        }

        Map<String, Object> workModeCounts = new LinkedHashMap<>();
        workModeCounts.put("ONSITE", onsiteJobs);
        workModeCounts.put("HYBRID", hybridJobs);
        workModeCounts.put("REMOTE", remoteJobs);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalJobs", totalJobs);
        stats.put("pendingJobs", pendingJobs);
        stats.put("activeJobs", activeJobs);
        stats.put("hiddenJobs", hiddenJobs);
        stats.put("rejectedJobs", rejectedJobs);
        stats.put("totalApplications", totalApplications);
        stats.put("totalCompanies", totalCompanies);
        stats.put("totalSkills", totalSkills);
        stats.put("workModeCounts", workModeCounts);
        stats.put("monthlyJobs", monthlyJobs);
        return stats;
    }
}
