package com.wms.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.entity.EquipmentBorrowRecord;
import com.wms.service.EquipmentBorrowRecordService;
import com.wms.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class EquipmentBorrowScheduler {

    private static final Logger logger = LoggerFactory.getLogger(EquipmentBorrowScheduler.class);

    @Autowired
    private EquipmentBorrowRecordService recordService;
    @Autowired
    private NotificationService notificationService;

    @Scheduled(cron = "0 0 8 * * ?")
    public void checkOverdueAndSendReminders() {
        logger.info("开始检测设备借用逾期状态...");
        LocalDateTime now = LocalDateTime.now();

        LambdaQueryWrapper<EquipmentBorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EquipmentBorrowRecord::getStatus, "picked_up")
               .eq(EquipmentBorrowRecord::getIsDeleted, 0);
        List<EquipmentBorrowRecord> records = recordService.list(wrapper);

        for (EquipmentBorrowRecord record : records) {
            if (record.getExpectedReturnTime() == null) continue;

            long daysUntilReturn = ChronoUnit.DAYS.between(now.toLocalDate(),
                    record.getExpectedReturnTime().toLocalDate());

            Integer applicantId = record.getApplicantId();
            if (applicantId == null) continue;

            if (daysUntilReturn < 0) {
                long overdueDays = Math.abs(daysUntilReturn);
                if (record.getOverdueFlag() == 0 || record.getOverdueDays() != (int) overdueDays) {
                    record.setOverdueFlag(1);
                    record.setOverdueDays((int) overdueDays);
                    recordService.updateById(record);

                    try {
                        notificationService.sendBorrowNotification(applicantId,
                                "设备借用已逾期", "您借用的设备(" + record.getApplicationNo() +
                                        ")已逾期" + overdueDays + "天，请尽快归还。", record.getId());
                    } catch (Exception e) {
                        logger.warn("发送逾期通知失败: recordId={}", record.getId(), e);
                    }
                }
            } else if (daysUntilReturn == 0) {
                try {
                    notificationService.sendBorrowNotification(applicantId,
                            "设备归还提醒", "您借用的设备(" + record.getApplicationNo() +
                                    ")今天到期，请及时归还。", record.getId());
                } catch (Exception e) {
                    logger.warn("发送到期通知失败: recordId={}", record.getId(), e);
                }
            } else if (daysUntilReturn == 1) {
                try {
                    notificationService.sendBorrowNotification(applicantId,
                            "设备归还提醒", "您借用的设备(" + record.getApplicationNo() +
                                    ")将于明天到期，请提前准备归还。", record.getId());
                } catch (Exception e) {
                    logger.warn("发送提前通知失败: recordId={}", record.getId(), e);
                }
            }
        }

        logger.info("设备借用逾期检测完成，共检查{}条记录", records.size());
    }
}
