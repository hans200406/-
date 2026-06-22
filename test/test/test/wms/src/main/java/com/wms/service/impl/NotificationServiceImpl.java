package com.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.Notification;
import com.wms.mapper.NotificationMapper;
import com.wms.service.NotificationService;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {

    @Override
    public void sendReservationNotification(Integer userId, String title, String content, Long relatedId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType("reservation");
        notification.setReadStatus(0);
        notification.setCreatedAt(new Date());
        notification.setRelatedId(relatedId);
        notification.setRelatedType("lab_reservation");
        save(notification);
    }

    @Override
    public void sendBorrowNotification(Integer userId, String title, String content, Integer relatedId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType("equipment_borrow");
        notification.setReadStatus(0);
        notification.setCreatedAt(new Date());
        notification.setRelatedId(relatedId != null ? relatedId.longValue() : null);
        notification.setRelatedType("equipment_borrow");
        save(notification);
    }
}