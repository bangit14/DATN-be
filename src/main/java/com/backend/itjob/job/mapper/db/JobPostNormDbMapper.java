package com.backend.itjob.job.mapper.db;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.backend.itjob.job.entity.JobPostNorm;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface JobPostNormDbMapper extends BaseMapper<JobPostNorm> {
}
