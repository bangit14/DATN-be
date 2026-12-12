package com.backend.itjob.job.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.backend.itjob.job.dto.request.CreateSkillRequest;
import com.backend.itjob.job.dto.request.UpdateSkillRequest;
import com.backend.itjob.job.dto.response.ListDataRes;
import com.backend.itjob.job.dto.response.SkillResponse;
import com.backend.itjob.job.entity.Skill;

import java.util.List;

public interface SkillService extends IService<Skill> {
    SkillResponse createSkill(CreateSkillRequest request);
    SkillResponse updateSkill(Long id, UpdateSkillRequest request);
    void deleteSkill(Long id);
    SkillResponse getSkill(Long id);
    ListDataRes<SkillResponse> searchSkills(String keyword);
    ListDataRes<SkillResponse> searchSkills(String keyword, int page, int size, Long categoryId);
    ListDataRes<SkillResponse> searchSkills(String keyword, int page, int size, Long categoryId, String sortBy, String sortDir);
    ListDataRes<SkillResponse> getSkillsByCategory(Long categoryId);
    List<SkillResponse> getSkillsByIds(List<Long> ids);
}
