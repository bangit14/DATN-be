package com.backend.itjob.cv.controller;

import com.backend.itjob.common.core.enums.SortDirectionEnum;
import com.backend.itjob.cv.dto.CvDetailDto;
import com.backend.itjob.cv.dto.CvPageRequest;
import com.backend.itjob.cv.dto.CvSummaryDto;
import com.backend.itjob.cv.dto.EmployerCvResponse;
import com.backend.itjob.cv.dto.OnlineCvPdfRequest;
import com.backend.itjob.cv.dto.OnlineCvRequest;
import com.backend.itjob.cv.dto.UpdateCvNameRequest;
import com.backend.itjob.cv.dto.response.ListDataRes;
import com.backend.itjob.cv.service.CvPdfExportService;
import com.backend.itjob.cv.service.CvService;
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
import java.util.UUID;

@RestController
@RequestMapping("/api/cv/v1")
@RequiredArgsConstructor
public class CvController {

    private final CvService cvService;
    private final CvPdfExportService cvPdfExportService;

    @PostMapping("/online")
    @PreAuthorize("hasAnyAuthority('STUDENT', 'CANDIDATE', 'ROLE_STUDENT', 'ROLE_CANDIDATE')")
    public ResponseEntity<CvDetailDto> createOnlineCv(
            @Valid @RequestBody OnlineCvRequest request,
            @AuthenticationPrincipal String studentId
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cvService.createOnlineCv(UUID.fromString(studentId), request));
    }

    @PutMapping("/{cvId}/online")
    @PreAuthorize("hasAnyAuthority('STUDENT', 'CANDIDATE', 'ROLE_STUDENT', 'ROLE_CANDIDATE')")
    public ResponseEntity<CvDetailDto> updateOnlineCv(
            @PathVariable("cvId") Long cvId,
            @Valid @RequestBody OnlineCvRequest request,
            @AuthenticationPrincipal String studentId
    ) {
        return ResponseEntity.ok(cvService.updateOnlineCv(cvId, UUID.fromString(studentId), request));
    }

    @PostMapping("/{cvId}/online/export-pdf")
    @PreAuthorize("hasAnyAuthority('STUDENT', 'CANDIDATE', 'ROLE_STUDENT', 'ROLE_CANDIDATE')")
    public ResponseEntity<CvDetailDto> exportOnlineCvPdf(
            @PathVariable("cvId") Long cvId,
            @Valid @RequestBody OnlineCvPdfRequest request,
            @AuthenticationPrincipal String studentId
    ) {
        return ResponseEntity.ok(cvService.exportOnlineCvPdf(cvId, UUID.fromString(studentId), request.getHtmlContent()));
    }

    @PostMapping("/upload")
    @PreAuthorize("hasAnyAuthority('STUDENT', 'CANDIDATE', 'ROLE_STUDENT', 'ROLE_CANDIDATE')")
    public ResponseEntity<CvSummaryDto> uploadNewCv(
            @RequestParam("file") MultipartFile file,
            @RequestParam("cvName") String cvName,
            @AuthenticationPrincipal String studentId
    ) {
        CvSummaryDto newCv = cvService.uploadExtractAndSaveCv(UUID.fromString(studentId), cvName, file);
        return new ResponseEntity<>(newCv, HttpStatus.CREATED);
    }

    @GetMapping("/my-cvs")
    @PreAuthorize("hasAnyAuthority('STUDENT', 'CANDIDATE', 'ROLE_STUDENT', 'ROLE_CANDIDATE')")
    public ResponseEntity<List<CvSummaryDto>> getMyCVs(
            @AuthenticationPrincipal String studentId
    ) {
        List<CvSummaryDto> cvs = cvService.findAllByStudentId(UUID.fromString(studentId));
        return ResponseEntity.ok(cvs);
    }

    @GetMapping("/{cvId}")
    @PreAuthorize("hasAnyAuthority('STUDENT', 'CANDIDATE', 'ROLE_STUDENT', 'ROLE_CANDIDATE')")
    public ResponseEntity<CvDetailDto> getCvById(
            @PathVariable("cvId") Long cvId,
            @AuthenticationPrincipal String studentId
    ) {
        CvDetailDto cvDetail = cvService.findCvDetailById(cvId, UUID.fromString(studentId));
        return ResponseEntity.ok(cvDetail);
    }

    @PutMapping("/{cvId}")
    @PreAuthorize("hasAnyAuthority('STUDENT', 'CANDIDATE', 'ROLE_STUDENT', 'ROLE_CANDIDATE')")
    public ResponseEntity<CvSummaryDto> updateCvName(
            @PathVariable("cvId") Long cvId,
            @RequestBody UpdateCvNameRequest request,
            @AuthenticationPrincipal String studentId
    ) {
        CvSummaryDto updatedCv = cvService.updateCvName(cvId, UUID.fromString(studentId), request.getNewCvName());
        return ResponseEntity.ok(updatedCv);
    }

    @DeleteMapping("/{cvId}")
    @PreAuthorize("hasAnyAuthority('STUDENT', 'CANDIDATE', 'ROLE_STUDENT', 'ROLE_CANDIDATE')")
    public ResponseEntity<Void> deleteCv(
            @PathVariable("cvId") Long cvId,
            @AuthenticationPrincipal String studentId
    ) {
        cvService.deleteCv(cvId, UUID.fromString(studentId));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{cvId}/set-default")
    @PreAuthorize("hasAnyAuthority('STUDENT', 'CANDIDATE', 'ROLE_STUDENT', 'ROLE_CANDIDATE')")
    public ResponseEntity<String> setDefaultCv(
            @PathVariable("cvId") Long cvId,
            @AuthenticationPrincipal String studentId
    ) {
        cvService.setDefaultCv(cvId, UUID.fromString(studentId));
        return ResponseEntity.ok("CV với id " + cvId + " đã được đặt làm mặc định.");
    }

    @PostMapping("/{cvId}/reprocess")
    @PreAuthorize("hasAnyAuthority('STUDENT', 'CANDIDATE', 'ROLE_STUDENT', 'ROLE_CANDIDATE')")
    public ResponseEntity<Void> reprocessCv(
            @PathVariable("cvId") Long cvId,
            @AuthenticationPrincipal String studentId
    ) {
        cvService.reprocessCv(cvId, UUID.fromString(studentId));
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/export-pdf")
    @PreAuthorize("hasAnyAuthority('STUDENT', 'CANDIDATE', 'ROLE_STUDENT', 'ROLE_CANDIDATE')")
    public ResponseEntity<byte[]> exportHtmlToPdf(@RequestBody String htmlContent) {
        byte[] pdfBytes = cvPdfExportService.exportToPdf(htmlContent);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "cv.pdf");
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

    @PostMapping({"/employer/filter", "/employer/search", "/employer/getCvPage"})
    @PreAuthorize("hasAnyAuthority('EMPLOYER', 'ROLE_EMPLOYER', 'ADMIN', 'ROLE_ADMIN', 'RECRUITER')")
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
    @PreAuthorize("hasAnyAuthority('EMPLOYER', 'ROLE_EMPLOYER', 'ADMIN', 'ROLE_ADMIN', 'RECRUITER')")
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
}
