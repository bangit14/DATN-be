package com.backend.itjob.common.notification.mapper.db;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.backend.itjob.common.notification.entity.Notification;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NotificationDbMapper extends BaseMapper<Notification> {
}
