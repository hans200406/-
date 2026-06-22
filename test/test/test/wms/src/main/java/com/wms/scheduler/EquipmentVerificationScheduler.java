package com.wms.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.entity.Equipment;
import com.wms.entity.EquipmentVerification;
import com.wms.service.EquipmentService;
import com.wms.service.EquipmentVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class EquipmentVerificationScheduler {

    @Autowired
    private EquipmentVerificationService equipmentVerificationService;
    
    @Autowired
    private EquipmentService equipmentService;

    @Scheduled(cron = "0 0 0 * * ?")
    public void updateExpiredVerifications() {
        LocalDate today = LocalDate.now();
        
        LambdaQueryWrapper<EquipmentVerification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EquipmentVerification::getReminderEnabled, true)
               .lt(EquipmentVerification::getNextVerificationDate, today)
               .isNotNull(EquipmentVerification::getNextVerificationDate);
        
        List<EquipmentVerification> expiredVerifications = equipmentVerificationService.list(wrapper);
        
        for (EquipmentVerification verification : expiredVerifications) {
            LocalDate nextDate = verification.getNextVerificationDate();
            verification.setLastCalibrationDate(nextDate);
            verification.setNextVerificationDate(null);
            verification.setReminderEnabled(false);
            verification.setUpdateTime(LocalDateTime.now());
            
            equipmentVerificationService.updateById(verification);
            
            syncEquipment(verification);
            System.out.println("已更新设备 " + verification.getAssetNo() + " 的检定提醒状态，过期日期：" + nextDate);
        }
        
        if (!expiredVerifications.isEmpty()) {
            System.out.println("定时任务：已更新 " + expiredVerifications.size() + " 条过期检定提醒记录");
        }
    }
    
    private void syncEquipment(EquipmentVerification verification) {
        LambdaQueryWrapper<Equipment> equipmentWrapper = new LambdaQueryWrapper<>();
        equipmentWrapper.eq(Equipment::getAssetNo, verification.getAssetNo());
        Equipment equipment = equipmentService.getOne(equipmentWrapper);
        
        if (equipment != null) {
            equipment.setLastCalibrationDate(verification.getLastCalibrationDate());
            equipment.setNextCalibrationDate(verification.getNextVerificationDate());
            equipment.setCalibrationReminder(verification.getReminderEnabled() ? 1 : 0);
            equipment.setUpdateTime(LocalDateTime.now());
            equipmentService.updateById(equipment);
        }
    }
}