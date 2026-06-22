package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.Notification;
import com.wms.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/notification")
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                    @RequestParam Integer userId) {
        logger.info("获取通知列表请求开始，pageNum: {}, pageSize: {}, userId: {}", pageNum, pageSize, userId);
        try {
            Page<Notification> page = new Page<>(pageNum, pageSize);
            QueryWrapper<Notification> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId);
            queryWrapper.orderByDesc("created_at");
            IPage<Notification> result = notificationService.page(page, queryWrapper);

            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("获取通知列表失败", e);
            return Map.of("code", 500, "msg", "获取列表失败", "error", e.getMessage());
        }
    }

    @GetMapping("/unreadCount")
    public Map<String, Object> getUnreadCount(@RequestParam Integer userId) {
        logger.info("获取未读通知数量请求开始，userId: {}", userId);
        try {
            QueryWrapper<Notification> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId);
            queryWrapper.eq("read_status", 0);
            long count = notificationService.count(queryWrapper);
            return Map.of("code", 200, "data", count);
        } catch (Exception e) {
            logger.error("获取未读通知数量失败", e);
            return Map.of("code", 500, "msg", "获取失败", "error", e.getMessage());
        }
    }

    @PostMapping("/read/{id}")
    public Map<String, Object> markAsRead(@PathVariable Long id) {
        logger.info("标记通知已读请求开始，id: {}", id);
        try {
            Notification notification = notificationService.getById(id);
            if (notification == null) {
                return Map.of("code", 404, "msg", "通知不存在");
            }
            notification.setReadStatus(1);
            notificationService.updateById(notification);
            return Map.of("code", 200, "msg", "标记成功");
        } catch (Exception e) {
            logger.error("标记通知已读失败", e);
            return Map.of("code", 500, "msg", "标记失败", "error", e.getMessage());
        }
    }

    @PostMapping("/readAll")
    public Map<String, Object> markAllAsRead(@RequestParam Integer userId) {
        logger.info("标记所有通知已读请求开始，userId: {}", userId);
        try {
            UpdateWrapper<Notification> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("user_id", userId);
            updateWrapper.eq("read_status", 0);
            updateWrapper.set("read_status", 1);
            notificationService.update(updateWrapper);
            return Map.of("code", 200, "msg", "全部标记成功");
        } catch (Exception e) {
            logger.error("标记所有通知已读失败", e);
            return Map.of("code", 500, "msg", "标记失败", "error", e.getMessage());
        }
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        logger.info("删除通知请求开始，id: {}", id);
        try {
            notificationService.removeById(id);
            return Map.of("code", 200, "msg", "删除成功");
        } catch (Exception e) {
            logger.error("删除通知失败", e);
            return Map.of("code", 500, "msg", "删除失败", "error", e.getMessage());
        }
    }
}