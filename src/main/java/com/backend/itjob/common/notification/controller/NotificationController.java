package com.backend.itjob.common.notification.controller;

import com.backend.itjob.common.dto.ApiResponse;
import com.backend.itjob.common.notification.entity.Notification;
import com.backend.itjob.common.notification.mapper.db.NotificationDbMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationDbMapper notificationDbMapper;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<Notification>>> getMyNotifications(
            @AuthenticationPrincipal String userIdStr) {
        Long userId = Long.valueOf(userIdStr);
        List<Notification> list = notificationDbMapper.selectList(
                new LambdaQueryWrapper<Notification>()
                        .eq(Notification::getRecipientId, userId)
                        .orderByDesc(Notification::getCreatedAt)
                        .last("LIMIT 100")
        );
        return ResponseEntity.ok(ApiResponse.success("NOTIFICATIONS_FETCHED", "Lấy danh sách thông báo thành công", list));
    }

    @PatchMapping("/{id}/read")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> markAsRead(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal String userIdStr) {
        Long userId = Long.valueOf(userIdStr);
        notificationDbMapper.update(null, new LambdaUpdateWrapper<Notification>()
                .set(Notification::isRead, true)
                .set(Notification::getReadAt, Instant.now())
                .eq(Notification::getId, id)
                .eq(Notification::getRecipientId, userId));
        return ResponseEntity.ok(ApiResponse.success("NOTIFICATION_READ", "Đã đánh dấu đã đọc", null));
    }

    @PatchMapping("/read-all")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(
            @AuthenticationPrincipal String userIdStr) {
        Long userId = Long.valueOf(userIdStr);
        notificationDbMapper.update(null, new LambdaUpdateWrapper<Notification>()
                .set(Notification::isRead, true)
                .set(Notification::getReadAt, Instant.now())
                .eq(Notification::getRecipientId, userId)
                .eq(Notification::isRead, false));
        return ResponseEntity.ok(ApiResponse.success("NOTIFICATIONS_READ_ALL", "Đã đánh dấu đọc tất cả", null));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal String userIdStr) {
        Long userId = Long.valueOf(userIdStr);
        notificationDbMapper.delete(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getId, id)
                .eq(Notification::getRecipientId, userId));
        return ResponseEntity.ok(ApiResponse.success("NOTIFICATION_DELETED", "Đã xóa thông báo", null));
    }
}
