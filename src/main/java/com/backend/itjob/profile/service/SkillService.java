package com.backend.itjob.profile.service;

import com.backend.itjob.profile.dto.skill.CreateSkillRequest;
import com.backend.itjob.profile.dto.skill.SkillResponse;
import com.backend.itjob.profile.dto.skill.UpdateSkillRequest;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.backend.itjob.profile.entity.Skill;

public interface SkillService extends IService<Skill> {
    SkillResponse createSkill(CreateSkillRequest request);
    SkillResponse updateSkill(Long id, UpdateSkillRequest request);
    SkillResponse getSkill(Long id);
    List<SkillResponse> getAllSkills();
    List<SkillResponse> searchSkills(String keyword);
    List<SkillResponse> getSkillsByCategory(Long categoryId);
    void deleteSkill(Long id);
}
