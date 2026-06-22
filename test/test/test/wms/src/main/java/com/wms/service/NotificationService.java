package com.wms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wms.entity.Notification;

public interface NotificationService extends IService<Notification> {
    void sendReservationNotification(Integer userId, String title, String content, Long relatedId);
    void sendBorrowNotification(Integer userId, String title, String content, Integer relatedId);
}