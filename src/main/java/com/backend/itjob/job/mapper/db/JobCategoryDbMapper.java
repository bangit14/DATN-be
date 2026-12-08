package com.backend.itjob.job.mapper.db;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.backend.itjob.job.entity.JobCategory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface JobCategoryDbMapper extends BaseMapper<JobCategory> {
}
