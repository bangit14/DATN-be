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
import java.util.UUID;

public interface CvService extends IService<CV> {

    ListDataRes<EmployerCvResponse> filterCvsForEmployer(CvPageRequest request);


//  Tải lên một file CV mới, lưu trữ và trả về thông tin tóm tắt.
    CvSummaryDto uploadExtractAndSaveCv(UUID studentId, String cvName, MultipartFile file);


//  Tìm tất cả CV (dạng tóm tắt) của một sinh viên.
    List<CvSummaryDto> findAllByStudentId(UUID studentId);


//  Tìm thông tin chi tiết của một CV, đồng thời xác thực quyền sở hữu.
    CvDetailDto findCvDetailById(Long cvId, UUID studentId);

    CvDetailDto createOnlineCv(UUID studentId, OnlineCvRequest request);

    CvDetailDto updateOnlineCv(Long cvId, UUID studentId, OnlineCvRequest request);

    CvDetailDto exportOnlineCvPdf(Long cvId, UUID studentId, String htmlContent);


//  Cập nhật tên của một CV, đồng thời xác thực quyền sở hữu.
    CvSummaryDto updateCvName(Long cvId, UUID studentId, String newCvName);


//  Xóa một CV, đồng thời xác thực quyền sở hữu.
    void deleteCv(Long cvId, UUID studentId);


//  Đặt một CV làm CV mặc định, đồng thời xác thực quyền sở hữu.
    void setDefaultCv(Long cvId, UUID studentId);

    /** Re-run NLP for a CV (e.g. after a FAILED status). Runs asynchronously. */
    void reprocessCv(Long cvId, UUID studentId);


//  Lấy dữ liệu có cấu trúc của một CV để gửi cho matching module.
//    Object getStructuredDataForMatching(Long cvId);


}
