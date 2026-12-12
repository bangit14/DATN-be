package com.backend.itjob.job.mapper.db;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.backend.itjob.job.dto.response.SkillResponse;
import com.backend.itjob.job.entity.Skill;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SkillDbMapper extends BaseMapper<Skill> {

    IPage<SkillResponse> searchSkillsPage(
            Page<?> page,
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            @Param("sortBy") String sortBy,
            @Param("sortDir") String sortDir
    );

    List<SkillResponse> searchSkillsWithCategory(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId
    );

    SkillResponse getSkillDetailWithCategory(@Param("id") Long id);

    List<SkillResponse> getSkillsBatchWithCategory(@Param("ids") List<Long> ids);
}
