package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.common.Result;
import com.wms.entity.Equipment;
import com.wms.entity.EquipmentVerification;
import com.wms.service.EquipmentService;
import com.wms.service.EquipmentVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/equipmentVerification")
public class EquipmentVerificationController {

    @Autowired
    private EquipmentVerificationService equipmentVerificationService;
    
    @Autowired
    private EquipmentService equipmentService;

    @GetMapping("/{assetNo}")
    public Result findByAssetNo(@PathVariable String assetNo) {
        EquipmentVerification verification = equipmentVerificationService.findByAssetNo(assetNo);
        return verification != null ? Result.suc(verification) : Result.suc(null);
    }

    @PostMapping("/save")
    public Result save(@RequestBody EquipmentVerification verification) {
        if (verification.getAssetNo() == null || verification.getAssetNo().trim().isEmpty()) {
            return Result.fail("设备编码不能为空");
        }

        EquipmentVerification existing = equipmentVerificationService.findByAssetNo(verification.getAssetNo());
        
        if (existing != null) {
            verification.setUpdateTime(LocalDateTime.now());
            boolean success = equipmentVerificationService.updateById(verification);
            if (success) {
                syncEquipment(verification);
            }
            return success ? Result.suc() : Result.fail("更新失败");
        } else {
            verification.setCreateTime(LocalDateTime.now());
            verification.setUpdateTime(LocalDateTime.now());
            boolean success = equipmentVerificationService.save(verification);
            if (success) {
                syncEquipment(verification);
            }
            return success ? Result.suc() : Result.fail("保存失败");
        }
    }
    
    private void syncEquipment(EquipmentVerification verification) {
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Equipment::getAssetNo, verification.getAssetNo());
        Equipment equipment = equipmentService.getOne(wrapper);
        
        if (equipment != null) {
            equipment.setLastCalibrationDate(verification.getLastCalibrationDate());
            equipment.setNextCalibrationDate(verification.getNextVerificationDate());
            equipment.setCalibrationReminder(verification.getReminderEnabled() ? 1 : 0);
            equipment.setUpdateTime(LocalDateTime.now());
            equipmentService.updateById(equipment);
            System.out.println("已同步检定提醒到设备主表：" + verification.getAssetNo());
        }
    }

    @PostMapping("/recordCalibration")
    public Result recordCalibration(@RequestBody EquipmentVerification verification) {
        if (verification.getAssetNo() == null || verification.getAssetNo().trim().isEmpty()) {
            return Result.fail("设备编码不能为空");
        }
        
        if (verification.getLastCalibrationDate() == null) {
            return Result.fail("上一次检定日期不能为空");
        }
        
        if (verification.getNextVerificationDate() == null) {
            return Result.fail("下一次检定日期不能为空");
        }

        EquipmentVerification existing = equipmentVerificationService.findByAssetNo(verification.getAssetNo());
        
        if (existing != null) {
            verification.setUpdateTime(LocalDateTime.now());
            boolean success = equipmentVerificationService.updateById(verification);
            return success ? Result.suc() : Result.fail("更新失败");
        } else {
            verification.setCreateTime(LocalDateTime.now());
            verification.setUpdateTime(LocalDateTime.now());
            boolean success = equipmentVerificationService.save(verification);
            return success ? Result.suc() : Result.fail("保存失败");
        }
    }

    @GetMapping("/delete/{assetNo}")
    public Result delete(@PathVariable String assetNo) {
        return equipmentVerificationService.removeById(assetNo) ? Result.suc() : Result.fail();
    }
}