package com.backend.itjob.profile.mapper.db;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.backend.itjob.profile.entity.CandidateSkill;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CandidateSkillDbMapper extends BaseMapper<CandidateSkill> {

    @Select("""
            select s.name
            from candidate_skills cs
            join candidate_profiles p on p.id = cs.candidate_id
            join skills s on s.id = cs.skill_id
            where p.user_id = #{userId}
            """)
    List<String> selectSkillNamesByUserId(Long userId);
}
