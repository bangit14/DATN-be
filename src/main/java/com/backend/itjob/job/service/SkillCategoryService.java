package com.backend.itjob.job.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.backend.itjob.job.dto.request.CreateCategoryRequest;
import com.backend.itjob.job.dto.request.UpdateCategoryRequest;
import com.backend.itjob.job.dto.response.ListDataRes;
import com.backend.itjob.job.dto.response.SkillCategoryResponse;
import com.backend.itjob.job.entity.SkillCategory;


public interface SkillCategoryService extends IService<SkillCategory> {
    SkillCategoryResponse createCategory(CreateCategoryRequest request);
    SkillCategoryResponse updateCategory(Long id, UpdateCategoryRequest request);
    void deleteCategory(Long id);
    SkillCategoryResponse getCategory(Long id);
    ListDataRes<SkillCategoryResponse> getAllCategories();
    ListDataRes<SkillCategoryResponse> getCategoriesPage(int page, int size, String keyword);
    ListDataRes<SkillCategoryResponse> getCategoriesPage(int page, int size, String keyword, String sortBy, String sortDir);
}
