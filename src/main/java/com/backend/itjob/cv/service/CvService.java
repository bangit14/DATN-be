package com.backend.itjob.cv.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.backend.itjob.cv.dto.CvDetailDto;
import com.backend.itjob.cv.dto.OnlineCvRequest;
import com.backend.itjob.cv.dto.CvPageRequest;
import com.backend.itjob.cv.dto.CvSummaryDto;
import com.backend.itjob.cv.dto.EmployerCvResponse;
import com.backend.itjob.cv.dto.response.ListDataRes;
import com.backend.itjob.cv.entity.CV;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CvService extends IService<CV> {

    ListDataRes<EmployerCvResponse> filterCvsForEmployer(CvPageRequest request);


//  Tải lên một file CV mới, lưu trữ và trả về thông tin tóm tắt.
    CvSummaryDto uploadExtractAndSaveCv(Long candidateUserId, String cvName, MultipartFile file);


//  Tìm tất cả CV (dạng tóm tắt) của một sinh viên.
    List<CvSummaryDto> findAllByCandidateUserId(Long candidateUserId);


//  Tìm thông tin chi tiết của một CV, đồng thời xác thực quyền sở hữu.
    CvDetailDto findCvDetailById(Long cvId, Long candidateUserId);

    CvDetailDto createOnlineCv(Long candidateUserId, OnlineCvRequest request);

    CvDetailDto updateOnlineCv(Long cvId, Long candidateUserId, OnlineCvRequest request);

    CvDetailDto exportOnlineCvPdf(Long cvId, Long candidateUserId, String htmlContent);


//  Cập nhật tên của một CV, đồng thời xác thực quyền sở hữu.
    CvSummaryDto updateCvName(Long cvId, Long candidateUserId, String newCvName);


//  Xóa một CV, đồng thời xác thực quyền sở hữu.
    void deleteCv(Long cvId, Long candidateUserId);


//  Đặt một CV làm CV mặc định, đồng thời xác thực quyền sở hữu.
    void setDefaultCv(Long cvId, Long candidateUserId);

    /** Rebuild cv_norms for a CV (e.g. after a FAILED status). Runs asynchronously. */
    void reprocessCv(Long cvId, Long candidateUserId);


//  Lấy dữ liệu có cấu trúc của một CV để gửi cho matching module.
//    Object getStructuredDataForMatching(Long cvId);


}
