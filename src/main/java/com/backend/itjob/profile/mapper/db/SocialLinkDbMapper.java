package com.backend.itjob.profile.mapper.db;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.backend.itjob.profile.entity.SocialLink;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SocialLinkDbMapper extends BaseMapper<SocialLink> {
}
