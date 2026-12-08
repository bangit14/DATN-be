package com.backend.itjob.auth.mapper.db;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.backend.itjob.auth.entity.UserAccount;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserAccountMapper extends BaseMapper<UserAccount> {
}
