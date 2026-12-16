package com.backend.itjob.cv.controller;

import com.backend.itjob.common.core.enums.SortDirectionEnum;
import com.backend.itjob.cv.dto.CvDetailDto;
import com.backend.itjob.cv.dto.CvPageRequest;
import com.backend.itjob.cv.dto.CvSummaryDto;
import com.backend.itjob.cv.dto.EmployerCvResponse;
import com.backend.itjob.cv.dto.OnlineCvPdfRequest;
import com.backend.itjob.cv.dto.OnlineCvRequest;
import com.backend.itjob.cv.dto.TalentPoolMatchResponse;
import com.backend.itjob.cv.dto.UpdateCvNameRequest;
import com.backend.itjob.cv.dto.response.ListDataRes;
import com.backend.itjob.cv.service.CvPdfExportService;
import com.backend.itjob.cv.service.CvService;
import com.backend.itjob.cv.service.TalentPoolMatchingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/cv/v1")
@RequiredArgsConstructor
public class CvController {

    private final CvService cvService;
    private final CvPdfExportService cvPdfExportService;
    private final TalentPoolMatchingService talentPoolMatchingService;

    @PostMapping("/online")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<CvDetailDto> createOnlineCv(
            @Valid @RequestBody OnlineCvRequest request,
            @AuthenticationPrincipal String candidateUserId
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cvService.createOnlineCv(Long.valueOf(candidateUserId), request));
    }

    @PutMapping("/{cvId}/online")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<CvDetailDto> updateOnlineCv(
            @PathVariable("cvId") Long cvId,
            @Valid @RequestBody OnlineCvRequest request,
            @AuthenticationPrincipal String candidateUserId
    ) {
        return ResponseEntity.ok(cvService.updateOnlineCv(cvId, Long.valueOf(candidateUserId), request));
    }

    @PostMapping("/{cvId}/online/export-pdf")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<CvDetailDto> exportOnlineCvPdf(
            @PathVariable("cvId") Long cvId,
            @Valid @RequestBody OnlineCvPdfRequest request,
            @AuthenticationPrincipal String candidateUserId
    ) {
        return ResponseEntity.ok(cvService.exportOnlineCvPdf(cvId, Long.valueOf(candidateUserId), request.getHtmlContent()));
    }

    @PostMapping("/upload")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<CvSummaryDto> uploadNewCv(
            @RequestParam("file") MultipartFile file,
            @RequestParam("cvName") String cvName,
            @AuthenticationPrincipal String candidateUserId
    ) {
        CvSummaryDto newCv = cvService.uploadExtractAndSaveCv(Long.valueOf(candidateUserId), cvName, file);
        return new ResponseEntity<>(newCv, HttpStatus.CREATED);
    }

    @GetMapping("/my-cvs")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<List<CvSummaryDto>> getMyCVs(
            @AuthenticationPrincipal String candidateUserId
    ) {
        List<CvSummaryDto> cvs = cvService.findAllByCandidateUserId(Long.valueOf(candidateUserId));
        return ResponseEntity.ok(cvs);
    }

    @GetMapping("/{cvId}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<CvDetailDto> getCvById(
            @PathVariable("cvId") Long cvId,
            @AuthenticationPrincipal String candidateUserId
    ) {
        CvDetailDto cvDetail = cvService.findCvDetailById(cvId, Long.valueOf(candidateUserId));
        return ResponseEntity.ok(cvDetail);
    }

    @PutMapping("/{cvId}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<CvSummaryDto> updateCvName(
            @PathVariable("cvId") Long cvId,
            @RequestBody UpdateCvNameRequest request,
            @AuthenticationPrincipal String candidateUserId
    ) {
        CvSummaryDto updatedCv = cvService.updateCvName(cvId, Long.valueOf(candidateUserId), request.getNewCvName());
        return ResponseEntity.ok(updatedCv);
    }

    @DeleteMapping("/{cvId}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<Void> deleteCv(
            @PathVariable("cvId") Long cvId,
            @AuthenticationPrincipal String candidateUserId
    ) {
        cvService.deleteCv(cvId, Long.valueOf(candidateUserId));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{cvId}/set-default")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<String> setDefaultCv(
            @PathVariable("cvId") Long cvId,
            @AuthenticationPrincipal String candidateUserId
    ) {
        cvService.setDefaultCv(cvId, Long.valueOf(candidateUserId));
        return ResponseEntity.ok("CV với id " + cvId + " đã được đặt làm mặc định.");
    }

    @PostMapping("/{cvId}/reprocess")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<Void> reprocessCv(
            @PathVariable("cvId") Long cvId,
            @AuthenticationPrincipal String candidateUserId
    ) {
        cvService.reprocessCv(cvId, Long.valueOf(candidateUserId));
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/export-pdf")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<byte[]> exportHtmlToPdf(@RequestBody String htmlContent) {
        byte[] pdfBytes = cvPdfExportService.exportToPdf(htmlContent);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "cv.pdf");
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

    @PostMapping({"/employer/filter", "/employer/search", "/employer/getCvPage"})
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    public ResponseEntity<ListDataRes<EmployerCvResponse>> filterCvsForEmployer(
            @RequestBody(required = false) CvPageRequest request
    ) {
        if (request == null) {
            request = new CvPageRequest();
        }
        ListDataRes<EmployerCvResponse> response = cvService.filterCvsForEmployer(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/employer/search")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    public ResponseEntity<ListDataRes<EmployerCvResponse>> searchCvsForEmployer(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "educationLevel", required = false) String educationLevel,
            @RequestParam(value = "yearsTotalMin", required = false) Double yearsTotalMin,
            @RequestParam(value = "yearsTotalMax", required = false) Double yearsTotalMax,
            @RequestParam(value = "isDefault", required = false) Boolean isDefault,
            @RequestParam(value = "pageIndex", defaultValue = "1") int pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "sortBy", required = false) String sortBy,
            @RequestParam(value = "sortDirection", required = false) String sortDirection
    ) {
        CvPageRequest request = new CvPageRequest();
        request.setPageIndex(pageIndex);
        request.setPageSize(pageSize);
        request.setKeyword(keyword);
        request.setEducationLevel(educationLevel);
        request.setYearsTotalMin(yearsTotalMin);
        request.setYearsTotalMax(yearsTotalMax);
        request.setIsDefault(isDefault);
        request.setSortBy(sortBy);
        if (sortDirection != null && !sortDirection.isBlank()) {
            request.setSortDirection(SortDirectionEnum.fromValue(sortDirection));
        }
        ListDataRes<EmployerCvResponse> response = cvService.filterCvsForEmployer(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/employer/talent-pool/matched")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    public ResponseEntity<TalentPoolMatchResponse> getMatchedTalentPool(
            @RequestParam(value = "jobPostId", required = false) Long jobPostId,
            @RequestParam(value = "minLevel", defaultValue = "1") int minLevel,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "skill", required = false) String skill,
            @RequestParam(value = "location", required = false) String location,
            @AuthenticationPrincipal String employerUserId
    ) {
        TalentPoolMatchResponse response = talentPoolMatchingService.getMatchedTalentPool(
                Long.valueOf(employerUserId), jobPostId, minLevel, keyword, skill, location
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/employer/talent-pool/refresh")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    public ResponseEntity<java.util.Map<String, Object>> refreshTalentPoolMatches(
            @RequestParam(value = "jobPostId", required = false) Long jobPostId,
            @AuthenticationPrincipal String employerUserId
    ) {
        boolean started = talentPoolMatchingService.refreshJobMatches(Long.valueOf(employerUserId), jobPostId);
        return ResponseEntity.accepted().body(java.util.Map.of("started", started));
    }
}
