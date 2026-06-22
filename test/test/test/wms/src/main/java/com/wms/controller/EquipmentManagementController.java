package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.QueryPageParam;
import com.wms.common.Result;
import com.wms.entity.Equipment;
import com.wms.entity.EquipmentManagement;
import com.wms.entity.EquipmentVerification;
import com.wms.entity.vo.EquipmentVO;
import com.wms.service.EquipmentManagementService;
import com.wms.service.EquipmentService;
import com.wms.service.EquipmentVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/equipmentManagement")
public class EquipmentManagementController {

    @Autowired
    private EquipmentManagementService equipmentManagementService;
    
    @Autowired
    private EquipmentService equipmentService;
    
    @Autowired
    private EquipmentVerificationService equipmentVerificationService;

    @GetMapping("/list")
    public Result list() {
        List<EquipmentManagement> list = equipmentManagementService.list();
        List<EquipmentVO> result = new ArrayList<>();
        for (EquipmentManagement mg : list) {
            result.add(convertToVO(mg));
        }
        return Result.suc(result);
    }

    @GetMapping("/{id}")
    public Result findById(@PathVariable Integer id) {
        EquipmentManagement equipment = equipmentManagementService.getById(id);
        return equipment != null ? Result.suc(convertToVO(equipment)) : Result.fail();
    }
    
    private EquipmentVO convertToVO(EquipmentManagement mg) {
        EquipmentVO vo = new EquipmentVO();
        vo.setId(mg.getId());
        vo.setEquipmentId(mg.getEquipmentId());
        vo.setAssetNo(mg.getAssetNo());
        vo.setStatus(mg.getStatus());
        vo.setLocation(mg.getLocation());
        vo.setResponsiblePerson(mg.getResponsiblePerson());
        vo.setAttachments(mg.getAttachments());
        vo.setCreateTime(mg.getCreateTime());
        vo.setUpdateTime(mg.getUpdateTime());
        
        if (mg.getEquipmentId() != null) {
            Equipment equipment = equipmentService.getById(mg.getEquipmentId());
            if (equipment != null) {
                vo.setName(equipment.getName());
                vo.setModel(equipment.getModel());
                vo.setCategory(equipment.getCategory());
                vo.setUnit(equipment.getUnit());
                vo.setPurchaseDate(equipment.getPurchaseDate());
                vo.setBrand(equipment.getBrand());
                vo.setSerialNumber(equipment.getSerialNumber());
                vo.setSpecification(equipment.getSpecification());
                vo.setDepartment(equipment.getDepartment());
                // 以 equipment 表的 quantity 为准，确保与设备登记页一致
                vo.setQuantity(equipment.getQuantity());
            }
        }
        // 如果 equipment 表中没有 quantity，使用 equipment_management 的 quantity
        if (vo.getQuantity() == null && mg.getQuantity() != null) {
            vo.setQuantity(mg.getQuantity());
        }
        
        if (mg.getAssetNo() != null) {
            EquipmentVerification verification = equipmentVerificationService.findByAssetNo(mg.getAssetNo());
            if (verification != null) {
                vo.setLastCalibrationDate(verification.getLastCalibrationDate());
                vo.setNextVerificationDate(verification.getNextVerificationDate());
                vo.setReminderEnabled(verification.getReminderEnabled());
                vo.setReminderDaysBefore(verification.getReminderDaysBefore());
            } else {
                vo.setReminderEnabled(false);
                vo.setReminderDaysBefore(30);
            }
        }
        
        return vo;
    }

    @PostMapping("/save")
    public Result save(@RequestBody EquipmentManagement equipment) {
        if (equipment.getEquipmentId() == null) {
            return Result.fail("请选择要关联的设备");
        }

        LambdaQueryWrapper<EquipmentManagement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EquipmentManagement::getEquipmentId, equipment.getEquipmentId());
        if (equipmentManagementService.count(wrapper) > 0) {
            return Result.fail("该设备已在管理中");
        }
        
        Equipment equipmentEntity = equipmentService.getById(equipment.getEquipmentId());
        if (equipmentEntity == null) {
            return Result.fail("所选设备不存在");
        }

        equipment.setCreateTime(LocalDateTime.now());
        equipment.setUpdateTime(LocalDateTime.now());
        equipment.setStatus(equipmentEntity.getStatus() != null ? equipmentEntity.getStatus() : 0);
        equipment.setQuantity(equipmentEntity.getQuantity() != null ? equipmentEntity.getQuantity() : 1);
        equipment.setLocation(equipmentEntity.getLocation());
        equipment.setResponsiblePerson(equipmentEntity.getResponsiblePerson());

        return equipmentManagementService.save(equipment) ? Result.suc() : Result.fail();
    }

    @PostMapping("/update")
    public Result update(@RequestBody EquipmentManagement equipment) {
        if (equipment.getId() == null) {
            return Result.fail("ID不能为空");
        }

        equipment.setUpdateTime(LocalDateTime.now());
        boolean success = equipmentManagementService.updateById(equipment);
        
        if (success) {
            // 如果请求中没有 equipmentId，从数据库查询
            Integer equipmentId = equipment.getEquipmentId();
            if (equipmentId == null) {
                EquipmentManagement dbRecord = equipmentManagementService.getById(equipment.getId());
                if (dbRecord != null) {
                    equipmentId = dbRecord.getEquipmentId();
                    equipment.setEquipmentId(equipmentId);
                }
            }
            if (equipmentId != null) {
                syncEquipment(equipment);
            }
        }
        
        return success ? Result.suc() : Result.fail();
    }
    
    private void syncEquipment(EquipmentManagement management) {
        Equipment equipment = equipmentService.getById(management.getEquipmentId());
        if (equipment != null) {
            equipment.setStatus(management.getStatus());
            equipment.setLocation(management.getLocation());
            equipment.setResponsiblePerson(management.getResponsiblePerson());
            if (management.getQuantity() != null) {
                equipment.setQuantity(management.getQuantity());
            }
            equipmentService.updateById(equipment);
        }
    }

    @GetMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        return equipmentManagementService.removeById(id) ? Result.suc() : Result.fail();
    }

    /**
     * 同步所有设备库存数量：将 equipment 表的 quantity 同步到 equipment_management 表
     */
    @PostMapping("/syncAllQuantities")
    public Result syncAllQuantities() {
        List<EquipmentManagement> allMgmt = equipmentManagementService.list();
        int synced = 0;
        for (EquipmentManagement mg : allMgmt) {
            if (mg.getEquipmentId() != null) {
                Equipment equipment = equipmentService.getById(mg.getEquipmentId());
                if (equipment != null) {
                    Integer eqQty = equipment.getQuantity();
                    if (eqQty == null) eqQty = 1;
                    if (!eqQty.equals(mg.getQuantity())) {
                        mg.setQuantity(eqQty);
                        mg.setUpdateTime(LocalDateTime.now());
                        equipmentManagementService.updateById(mg);
                        synced++;
                    }
                }
            }
        }
        return Result.suc(Map.of("synced", synced, "total", allMgmt.size()));
    }

    @PostMapping("/listPage")
    public Result listPage(@RequestBody QueryPageParam query) {
        Page<EquipmentManagement> page = new Page<>();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());

        LambdaQueryWrapper<EquipmentManagement> wrapper = new LambdaQueryWrapper<>();
        
        // 应用搜索过滤条件
        if (query.getParam() != null) {
            String assetNo = (String) query.getParam().get("assetNo");
            String name = (String) query.getParam().get("name");
            String category = (String) query.getParam().get("category");
            String location = (String) query.getParam().get("location");
            String status = (String) query.getParam().get("status");
            String responsiblePerson = (String) query.getParam().get("responsiblePerson");

            if (assetNo != null && !assetNo.isEmpty() && !"null".equals(assetNo)) {
                wrapper.like(EquipmentManagement::getAssetNo, assetNo);
            }
            if (location != null && !location.isEmpty() && !"null".equals(location)) {
                wrapper.like(EquipmentManagement::getLocation, location);
            }
            if (status != null && !status.isEmpty() && !"null".equals(status)) {
                wrapper.eq(EquipmentManagement::getStatus, Integer.parseInt(status));
            }
            if (responsiblePerson != null && !responsiblePerson.isEmpty() && !"null".equals(responsiblePerson)) {
                wrapper.like(EquipmentManagement::getResponsiblePerson, responsiblePerson);
            }
            
            // name 和 category 需要 JOIN equipment 表查询，这里先通过 equipmentId 子查询
            if ((name != null && !name.isEmpty() && !"null".equals(name)) ||
                (category != null && !category.isEmpty() && !"null".equals(category))) {
                com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Equipment> eqWrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
                if (name != null && !name.isEmpty() && !"null".equals(name)) {
                    eqWrapper.like(Equipment::getName, name);
                }
                if (category != null && !category.isEmpty() && !"null".equals(category)) {
                    eqWrapper.eq(Equipment::getCategory, category);
                }
                eqWrapper.select(Equipment::getId);
                List<Object> equipmentIds = equipmentService.listObjs(eqWrapper);
                if (equipmentIds != null && !equipmentIds.isEmpty()) {
                    wrapper.in(EquipmentManagement::getEquipmentId, equipmentIds);
                } else {
                    // 没有匹配的设备，返回空结果
                    return Result.suc(new ArrayList<>(), 0L);
                }
            }
        }
        
        wrapper.orderByDesc(EquipmentManagement::getCreateTime);

        IPage<EquipmentManagement> mgPage = equipmentManagementService.page(page, wrapper);
        List<EquipmentVO> resultList = new ArrayList<>();
        
        for (EquipmentManagement mg : mgPage.getRecords()) {
            resultList.add(convertToVO(mg));
        }
        
        return Result.suc(resultList, mgPage.getTotal());
    }

    @GetMapping("/getStatusOptions")
    public Result getStatusOptions() {
        List<Map<String, Object>> options = List.of(
            Map.of("value", 0, "label", "在库-可用"),
            Map.of("value", 1, "label", "在库-待维修"),
            Map.of("value", 2, "label", "在库-已预约"),
            Map.of("value", 3, "label", "借出"),
            Map.of("value", 4, "label", "送修"),
            Map.of("value", 5, "label", "报废"),
            Map.of("value", 6, "label", "丢失")
        );
        return Result.suc(options);
    }
}