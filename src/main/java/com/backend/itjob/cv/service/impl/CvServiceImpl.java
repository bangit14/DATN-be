package com.backend.itjob.cv.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.backend.itjob.application.entity.Application;
import com.backend.itjob.application.enums.ApplicationStatus;
import com.backend.itjob.application.mapper.db.ApplicationDbMapper;
import com.backend.itjob.profile.service.CandidateService;
import com.backend.itjob.common.core.enums.FilterOpEnum;
import com.backend.itjob.common.core.utils.PropertyColumnUtil;
import com.backend.itjob.cv.dto.*;
import com.backend.itjob.cv.dto.response.ListDataRes;
import com.backend.itjob.cv.entity.CV;
import com.backend.itjob.cv.entity.CvNorm;
import com.backend.itjob.cv.exception.CvInUseException;
import com.backend.itjob.cv.exception.ResourceNotFoundException;
import com.backend.itjob.cv.mapper.db.CVDbMapper;
import com.backend.itjob.cv.mapper.db.CvNormDbMapper;
import com.backend.itjob.cv.service.CvNormService;
import com.backend.itjob.cv.service.CvPdfExportService;
import com.backend.itjob.cv.service.CvService;
import com.backend.itjob.common.storage.S3FileStorageService;
import com.backend.itjob.cv.util.CvTextExtractor;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CvServiceImpl extends ServiceImpl<CVDbMapper, CV> implements CvService {
    private final CVDbMapper cvDbMapper;
    private final CvNormDbMapper cvNormDbMapper;
    private final S3FileStorageService s3FileStorageService;
    private final CvNormService cvNormService;
    private final CvPdfExportService cvPdfExportService;
    private final CandidateService candidateService;
    private final ApplicationDbMapper applicationDbMapper;
    private final ApplicationEventPublisher eventPublisher;

    private static final Logger log = LoggerFactory.getLogger(CvServiceImpl.class);

    @Override
    @Transactional
    public CvSummaryDto uploadExtractAndSaveCv(Long candidateUserId, String cvName, MultipartFile file) {
        String fileKey;
        String rawText;
        try {
            rawText = CvTextExtractor.extractText(
                    file.getInputStream(),
                    file.getOriginalFilename()
            );
            fileKey = s3FileStorageService.storeFileKey(file);
        } catch (IOException e) {
            throw new RuntimeException("Lỗi khi lưu file: " + file.getOriginalFilename(), e);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi trích xuất nội dung CV: " + file.getOriginalFilename(), e);
        }

        Long existingCount = cvDbMapper.selectCount(
                new LambdaQueryWrapper<CV>().eq(CV::getCandidateUserId, candidateUserId)
        );
        boolean isFirstCv = (existingCount == null || existingCount == 0);

        CV newCv = new CV();
        newCv.setCandidateUserId(candidateUserId);
        newCv.setCvName(cvName);
        newCv.setCvUrl(fileKey);
        newCv.setDefault(isFirstCv);
        newCv.setRawText(rawText);
        newCv.setNlpStatus("PENDING");

        cvDbMapper.insert(newCv);

        try {
            log.info("Đang cập nhật CV URL cho ứng viên {} trong Profile domain...", candidateUserId);
            candidateService.updateCvUrl(candidateUserId, fileKey);
        } catch (Exception e) {
            log.error("Lỗi khi cập nhật CV URL cho ứng viên {}: {}", candidateUserId, e.getMessage());
        }

        eventPublisher.publishEvent(new CvUploadedEvent(newCv.getId(), rawText));

        return mapToCvSummaryDto(newCv);
    }

    private CvSummaryDto mapToCvSummaryDto(CV cv) {
        return CvSummaryDto.builder()
                .id(cv.getId())
                .cvName(cv.getCvName())
                .templateKey(cv.getTemplateKey())
                .cvUrl(s3FileStorageService.presignedUrl(cv.getCvUrl()))
                .pdfUrl(s3FileStorageService.presignedUrl(cv.getPdfUrl()))
                .isDefault(cv.isDefault())
                .createdAt(cv.getCreatedAt())
                .updatedAt(cv.getUpdatedAt())
                .build();
    }

    private CvDetailDto mapToCvDetailDto(CV cv) {
        return CvDetailDto.builder()
                .id(cv.getId())
                .candidateUserId(cv.getCandidateUserId())
                .cvName(cv.getCvName())
                .templateKey(cv.getTemplateKey())
                .contentJson(cv.getContentJson())
                .rawText(cv.getRawText())
                .cvUrl(s3FileStorageService.presignedUrl(cv.getCvUrl()))
                .pdfUrl(s3FileStorageService.presignedUrl(cv.getPdfUrl()))
                .isDefault(cv.isDefault())
                .createdAt(cv.getCreatedAt())
                .updatedAt(cv.getUpdatedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CvSummaryDto> findAllByCandidateUserId(Long candidateUserId) {
        List<CV> cvs = cvDbMapper.selectList(
                new LambdaQueryWrapper<CV>().eq(CV::getCandidateUserId, candidateUserId)
        );
        return cvs.stream()
                .map(this::mapToCvSummaryDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CvDetailDto findCvDetailById(Long cvId, Long candidateUserId) {
        CV cv = cvDbMapper.selectOne(
                new LambdaQueryWrapper<CV>()
                        .eq(CV::getId, cvId)
                        .eq(CV::getCandidateUserId, candidateUserId)
        );
        if (cv == null) {
            throw new ResourceNotFoundException("Không tìm thấy CV hoặc bạn không có quyền xem CV này.");
        }
        return mapToCvDetailDto(cv);
    }

    @Override
    @Transactional
    public CvDetailDto createOnlineCv(Long candidateUserId, OnlineCvRequest request) {
        CV cv = new CV();
        cv.setCandidateUserId(candidateUserId);
        cv.setCvName(request.getCvName().trim());
        cv.setTemplateKey(request.getTemplateKey().trim());
        cv.setContentJson(request.getContentJson());
        cv.setDefault(!cvDbMapper.exists(new LambdaQueryWrapper<CV>().eq(CV::getCandidateUserId, candidateUserId)));
        cv.setCreatedAt(OffsetDateTime.now());
        cv.setUpdatedAt(OffsetDateTime.now());
        cvDbMapper.insert(cv);
        eventPublisher.publishEvent(new CvUploadedEvent(cv.getId(), cv.getContentJson()));
        return mapToCvDetailDto(cv);
    }

    @Override
    @Transactional
    public CvDetailDto updateOnlineCv(Long cvId, Long candidateUserId, OnlineCvRequest request) {
        CV cv = findOwnedCv(cvId, candidateUserId);
        cv.setCvName(request.getCvName().trim());
        cv.setTemplateKey(request.getTemplateKey().trim());
        cv.setContentJson(request.getContentJson());
        cv.setUpdatedAt(OffsetDateTime.now());
        cvDbMapper.updateById(cv);
        eventPublisher.publishEvent(new CvUploadedEvent(cv.getId(), cv.getContentJson()));
        return mapToCvDetailDto(cv);
    }

    @Override
    @Transactional
    public CvDetailDto exportOnlineCvPdf(Long cvId, Long candidateUserId, String htmlContent) {
        CV cv = findOwnedCv(cvId, candidateUserId);
        byte[] pdfBytes = cvPdfExportService.exportToPdf(htmlContent);

        try {
            String previousPdfKey = cv.getPdfUrl();
            String pdfKey = s3FileStorageService.storeGeneratedPdfKey(candidateUserId, cvId, pdfBytes);
            cv.setPdfUrl(pdfKey);
            cv.setUpdatedAt(OffsetDateTime.now());
            cvDbMapper.updateById(cv);
            // applications keep the key of the PDF as it was when the candidate applied; employers still open that file
            boolean submitted = applicationDbMapper.exists(new LambdaQueryWrapper<Application>()
                    .eq(Application::getCvFileKeySnapshot, previousPdfKey));
            if (previousPdfKey != null && !previousPdfKey.isBlank() && !submitted) {
                s3FileStorageService.deleteFile(previousPdfKey);
            }
            return mapToCvDetailDto(cv);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to store generated CV PDF", exception);
        }
    }

    @Override
    @Transactional
    public CvSummaryDto updateCvName(Long cvId, Long candidateUserId, String newCvName) {
        CV cv = cvDbMapper.selectById(cvId);
        if (cv == null) {
            throw new ResourceNotFoundException("Không tìm thấy CV");
        }
        if (!cv.getCandidateUserId().equals(candidateUserId)) {
            throw new SecurityException("CV này không phải của bạn!");
        }
        cv.setCvName(newCvName);
        cvDbMapper.updateById(cv);
        return mapToCvSummaryDto(cv);
    }

    @Override
    @Transactional
    public void deleteCv(Long cvId, Long candidateUserId) {
        CV cv = cvDbMapper.selectOne(
                new LambdaQueryWrapper<CV>()
                        .eq(CV::getId, cvId)
                        .eq(CV::getCandidateUserId, candidateUserId)
        );
        if (cv == null) {
            throw new ResourceNotFoundException("Không tìm thấy CV hoặc bạn không có quyền xóa CV này.");
        }

        boolean inUse = applicationDbMapper.exists(new LambdaQueryWrapper<Application>()
                .eq(Application::getCandidateUserId, candidateUserId)
                .eq(Application::getCvId, cvId)
                .ne(Application::getStatus, ApplicationStatus.WITHDRAWN));
        if (inUse) {
            throw new CvInUseException("CV này đang được dùng trong đơn ứng tuyển, không thể xóa.");
        }

        try {
            s3FileStorageService.deleteFile(cv.getCvUrl());
            s3FileStorageService.deleteFile(cv.getPdfUrl());
        } catch (Exception e) {
            log.warn("Không thể xóa file trên S3: {}", cv.getCvUrl(), e);
        }

        cvDbMapper.deleteById(cvId);
    }

    @Override
    @Transactional
    public void setDefaultCv(Long cvId, Long candidateUserId) {
        // Reset all candidate's CVs to not default
        cvDbMapper.update(
                null,
                new LambdaUpdateWrapper<CV>()
                        // not set(CV::isDefault, ..): Lombok's isDefault() reads as property "default", which has no column cache
                        .setSql("is_default = false")
                        .eq(CV::getCandidateUserId, candidateUserId)
        );

        CV cv = cvDbMapper.selectOne(
                new LambdaQueryWrapper<CV>()
                        .eq(CV::getId, cvId)
                        .eq(CV::getCandidateUserId, candidateUserId)
        );
        if (cv == null) {
            throw new ResourceNotFoundException("CV không tồn tại");
        }
        cv.setDefault(true);
        cvDbMapper.updateById(cv);
    }

    @Override
    @Transactional
    public void reprocessCv(Long cvId, Long candidateUserId) {
        CV cv = findOwnedCv(cvId, candidateUserId);
        if (cv.getRawText() == null || cv.getRawText().isBlank()) {
            throw new ResourceNotFoundException("CV không có nội dung văn bản để phân tích.");
        }
        cv.setNlpStatus("PENDING");
        cvDbMapper.updateById(cv);
        eventPublisher.publishEvent(new CvUploadedEvent(cvId, cv.getRawText()));
    }

    private CV findOwnedCv(Long cvId, Long candidateUserId) {
        CV cv = cvDbMapper.selectOne(
                new LambdaQueryWrapper<CV>()
                        .eq(CV::getId, cvId)
                        .eq(CV::getCandidateUserId, candidateUserId)
        );
        if (cv == null) {
            throw new ResourceNotFoundException("CV not found or you do not have permission to access it.");
        }
        return cv;
    }

    @Override
    @Transactional(readOnly = true)
    public ListDataRes<EmployerCvResponse> filterCvsForEmployer(CvPageRequest request) {
        if (request == null) {
            request = new CvPageRequest();
        }

        MappedCvQuery query = buildMappedCvQuery(request);

        Page<CV> page = new Page<>(query.getPageIndex(), query.getPageSize());

        List<CV> cvList = cvDbMapper.getCvPageForEmployer(page, query);

        if (!cvList.isEmpty()) {
            List<Long> cvIds = cvList.stream().map(CV::getId).collect(Collectors.toList());
            List<CvNorm> norms = cvNormDbMapper.selectList(
                    new LambdaQueryWrapper<CvNorm>().in(CvNorm::getCvId, cvIds));
            if (norms != null && !norms.isEmpty()) {
                Map<Long, CvNorm> normMap = norms.stream()
                        .collect(Collectors.toMap(CvNorm::getCvId, n -> n, (a, b) -> a));
                for (CV cv : cvList) {
                    cv.setCvNorm(normMap.get(cv.getId()));
                }
            }
        }

        List<EmployerCvResponse> responses = cvList.stream()
                .map(this::mapToEmployerCvResponse)
                .collect(Collectors.toList());

        return new ListDataRes<>(responses, page);
    }

    private EmployerCvResponse mapToEmployerCvResponse(CV cv) {
        if (cv == null) return null;
        EmployerCvResponse.EmployerCvResponseBuilder builder = EmployerCvResponse.builder()
                .id(cv.getId())
                .candidateUserId(cv.getCandidateUserId())
                .fullName(cv.getCandidateName())
                .headline(cv.getCandidateHeadline())
                .address(cv.getCandidateAddress())
                .avatarUrl(s3FileStorageService.presignedUrl(cv.getCandidateAvatarKey()))
                .experienceYears(cv.getCandidateExperienceYears())
                .openToWork(cv.getCandidateOpenToWork())
                .skills(cv.getCandidateSkills() == null ? List.of() : List.of(cv.getCandidateSkills().split("\\|\\|")))
                .cvName(cv.getCvName())
                .templateId(cv.getTemplateId())
                .cvUrl(s3FileStorageService.presignedUrl(cv.getCvUrl()))
                .pdfUrl(s3FileStorageService.presignedUrl(cv.getPdfUrl()))
                .isDefault(cv.isDefault())
                .nlpStatus(cv.getNlpStatus())
                .processedAt(cv.getProcessedAt())
                .createdAt(cv.getCreatedAt())
                .updatedAt(cv.getUpdatedAt());

        CvNorm norm = cv.getCvNorm();
        if (norm != null) {
            builder.yearsTotal(norm.getYearsTotal())
                    .educationLevel(norm.getEducationLevel())
                    .modelVersion(norm.getModelVersion())
                    .skillsNorm(norm.getSkillsNorm())
                    .experienceTitles(norm.getExperienceTitles())
                    .experienceAreas(norm.getExperienceAreas())
                    .educationMajors(norm.getEducationMajors());
        }

        return builder.build();
    }

    private MappedCvQuery buildMappedCvQuery(CvPageRequest request) {
        List<GroupMappedCvFieldFilter> mappedGroups = mapGroupFilters(request.getCvFieldFilter());

        MappedCvQuery query = new MappedCvQuery();
        query.setPageIndex(request.getPageIndex());
        query.setPageSize(request.getPageSize());
        query.setKeyword(request.getKeyword() != null ? request.getKeyword().trim() : null);
        query.setCandidateUserId(request.getCandidateUserId());
        query.setIsDefault(request.getIsDefault());
        query.setNlpStatus(request.getNlpStatus() != null ? request.getNlpStatus().trim() : null);
        query.setEducationLevel(request.getEducationLevel() != null ? request.getEducationLevel().trim() : null);
        query.setSkill(request.getSkill() != null ? request.getSkill().trim() : null);
        query.setLocation(request.getLocation() != null ? request.getLocation().trim() : null);
        query.setYearsTotalMin(request.getYearsTotalMin());
        query.setYearsTotalMax(request.getYearsTotalMax());
        query.setCvIds(request.getCvIds());
        query.setFilters(mappedGroups);
        query.setHaveFilter(!mappedGroups.isEmpty());

        if (request.getSortBy() != null && !request.getSortBy().isBlank()) {
            String sortField = request.getSortBy().trim();
            String alias = isNormField(sortField) ? "t1." : "t0.";
            Class<?> entityClass = isNormField(sortField) ? CvNorm.class : CV.class;
            String sortCol = PropertyColumnUtil.getColumn(entityClass, sortField);
            if (sortCol == null && sortField.matches("^[a-zA-Z0-9_]+$")) {
                sortCol = sortField;
            }
            if (sortCol != null) {
                query.setSortBy(alias + sortCol);
                query.setSortDirection(request.getSortDirection() != null ? request.getSortDirection().getDisplayName() : "DESC");
            }
        }

        return query;
    }

    private List<GroupMappedCvFieldFilter> mapGroupFilters(List<List<CvFieldFilter>> rawGroups) {
        if (rawGroups == null || rawGroups.isEmpty()) {
            return Collections.emptyList();
        }

        List<GroupMappedCvFieldFilter> mappedGroups = new ArrayList<>();
        for (List<CvFieldFilter> orGroup : rawGroups) {
            if (orGroup == null || orGroup.isEmpty()) continue;

            List<MappedCvFieldFilter> andFilters = new ArrayList<>();
            for (CvFieldFilter filter : orGroup) {
                MappedCvFieldFilter mapped = mapFieldFilter(filter);
                if (mapped != null) {
                    andFilters.add(mapped);
                }
            }

            if (!andFilters.isEmpty()) {
                GroupMappedCvFieldFilter group = new GroupMappedCvFieldFilter();
                group.setFilters(andFilters);
                mappedGroups.add(group);
            }
        }
        return mappedGroups;
    }

    private MappedCvFieldFilter mapFieldFilter(CvFieldFilter filter) {
        if (filter == null || filter.getField() == null || filter.getField().isBlank()
                || filter.getValue() == null || filter.getValue().isBlank()) {
            return null;
        }

        String fieldName = filter.getField().trim();
        boolean isNorm = isNormField(fieldName);
        String alias = isNorm ? "t1." : "t0.";
        Class<?> entityClass = isNorm ? CvNorm.class : CV.class;

        String col = PropertyColumnUtil.getColumn(entityClass, fieldName);
        if (col == null || col.isBlank()) {
            if (fieldName.matches("^[a-zA-Z0-9_]+$")) {
                col = fieldName;
            } else {
                return null;
            }
        }

        FilterOpEnum op = (filter.getOp() != null) ? filter.getOp() : FilterOpEnum.EQUAL;
        String val = filter.getValue().trim();

        MappedCvFieldFilter r = new MappedCvFieldFilter();
        r.setAlias(alias);
        r.setField(col);
        r.setOp(" " + op.getSqlOp() + " ");

        if (op == FilterOpEnum.CONTAINS || op == FilterOpEnum.DO_NOT_CONTAIN) {
            if (!val.startsWith("%") && !val.endsWith("%")) {
                val = "%" + val + "%";
            }
            r.setValue(val);
            r.setListValue(false);
        } else if (op == FilterOpEnum.IN || op == FilterOpEnum.NOT_IN) {
            String[] tokens = val.replace("[", "").replace("]", "").split(",");
            List<String> elList = new ArrayList<>();
            for (String t : tokens) {
                String trimmed = t.trim().replace("\"", "").replace("'", "");
                if (!trimmed.isEmpty()) {
                    elList.add(trimmed);
                }
            }
            r.setValue(elList);
            r.setListValue(true);
        } else {
            r.setValue(val);
            r.setListValue(false);
        }

        return r;
    }

    private boolean isNormField(String field) {
        if (field == null) return false;
        String f = field.toLowerCase();
        return f.contains("year") || f.contains("education") || f.contains("model");
    }
}
