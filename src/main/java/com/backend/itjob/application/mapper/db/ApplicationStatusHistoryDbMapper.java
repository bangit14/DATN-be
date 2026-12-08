package com.backend.itjob.application.mapper.db;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.backend.itjob.application.entity.ApplicationStatusHistory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ApplicationStatusHistoryDbMapper extends BaseMapper<ApplicationStatusHistory> {
}
