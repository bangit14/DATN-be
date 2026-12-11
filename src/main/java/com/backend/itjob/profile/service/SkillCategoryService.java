package com.backend.itjob.profile.service;

import com.backend.itjob.profile.dto.skill.CreateCategoryRequest;
import com.backend.itjob.profile.dto.skill.SkillCategoryResponse;
import com.backend.itjob.profile.dto.skill.UpdateCategoryRequest;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.backend.itjob.profile.entity.SkillCategory;

public interface SkillCategoryService extends IService<SkillCategory> {
    SkillCategoryResponse createCategory(CreateCategoryRequest request);
    SkillCategoryResponse updateCategory(Long id, UpdateCategoryRequest request);
    SkillCategoryResponse getCategory(Long id);
    List<SkillCategoryResponse> getAllCategories();
    void deleteCategory(Long id);
}
