package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.QueryPageParam;
import com.wms.common.Result;
import com.wms.entity.*;
import com.wms.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RestController
@RequestMapping("/equipmentBorrow")
public class EquipmentBorrowController {

    private static final Logger logger = LoggerFactory.getLogger(EquipmentBorrowController.class);

    @Autowired
    private EquipmentBorrowRecordService recordService;
    @Autowired
    private EquipmentBorrowItemService itemService;
    @Autowired
    private EquipmentService equipmentService;
    @Autowired
    private EquipmentManagementService equipmentManagementService;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private UserService userService;

    @GetMapping("/availableEquipment")
    public Result availableEquipment(@RequestParam(required = false) String name,
                                     @RequestParam(required = false) String category,
                                     @RequestParam(required = false) String model) {
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Equipment::getStatus, 0)
               .eq(Equipment::getIsDeleted, 0);
        if (name != null && !name.isEmpty()) {
            wrapper.like(Equipment::getName, name);
        }
        if (category != null && !category.isEmpty()) {
            wrapper.like(Equipment::getCategory, category);
        }
        if (model != null && !model.isEmpty()) {
            wrapper.like(Equipment::getModel, model);
        }
        return Result.suc(equipmentService.list(wrapper));
    }

    @PostMapping("/apply")
    @Transactional
    public Result apply(@RequestBody Map<String, Object> params) {
        try {
            logger.info("收到设备借用申请: {}", params);
            
            EquipmentBorrowRecord record = new EquipmentBorrowRecord();

            String applicantName = (String) params.get("applicantName");
            String applicantPhone = (String) params.get("applicantPhone");
            Object applicantIdObj = params.get("applicantId");
            
            // 参数校验
            if (applicantName == null || applicantName.isEmpty()) {
                return Result.fail("申请人姓名不能为空");
            }
            if (applicantPhone == null || applicantPhone.isEmpty()) {
                return Result.fail("申请人电话不能为空");
            }
            
            Integer applicantId = null;
            if (applicantIdObj != null) {
                if (applicantIdObj instanceof Integer) {
                    applicantId = (Integer) applicantIdObj;
                } else if (applicantIdObj instanceof String) {
                    applicantId = Integer.parseInt((String) applicantIdObj);
                }
            }
            
            record.setApplicantName(applicantName);
            record.setApplicantPhone(applicantPhone);
            record.setApplicantId(applicantId);
            record.setPurpose((String) params.get("purpose"));
            record.setUseLocation((String) params.get("useLocation"));

            Object retObj = params.get("expectedReturnTime");
            if (retObj != null) {
                String returnTimeStr = retObj.toString();
                // 如果只有日期没有时间，添加默认时间 17:00:00
                if (returnTimeStr.length() == 10) {
                    returnTimeStr += "T17:00:00";
                } else if (!returnTimeStr.contains("T")) {
                    returnTimeStr = returnTimeStr.replace(" ", "T") + ":00";
                }
                record.setExpectedReturnTime(LocalDateTime.parse(returnTimeStr));
            }

            String applicationNo = generateApplicationNo();
            record.setApplicationNo(applicationNo);

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) params.get("items");
            int equipmentCount = items != null ? items.size() : 0;
            record.setEquipmentCount(equipmentCount);

            // 判断是否需要导师审批
            boolean requiresAdvisor = false;

            // 1. 优先使用前端传入的值
            Object requiresAdvisorObj = params.get("requiresAdvisor");
            if (requiresAdvisorObj != null) {
                requiresAdvisor = (Integer) requiresAdvisorObj == 1;
            }

            // 2. 如果前端没有指定，且申请人是学生，检查是否包含重要设备
            if (!requiresAdvisor) {
                boolean isStudent = false;
                if (applicantId != null) {
                    User user = userService.getById(applicantId);
                    if (user != null && user.getRoleId() != null && user.getRoleId() != 0 && user.getRoleId() != 1) {
                        isStudent = true;
                    }
                } else {
                    isStudent = true;
                }

                if (isStudent && items != null) {
                    for (Map<String, Object> item : items) {
                        Integer equipmentId = (Integer) item.get("equipmentId");
                        if (equipmentId != null) {
                            Equipment eq = equipmentService.getById(equipmentId);
                            if (eq != null && eq.getIsImportant() != null && eq.getIsImportant() == 1) {
                                requiresAdvisor = true;
                                break;
                            }
                        }
                    }
                }
            }

            record.setRequiresAdvisor(requiresAdvisor ? 1 : 0);

            if (requiresAdvisor) {
                record.setAdvisorId(params.get("advisorId") != null ? (Integer) params.get("advisorId") : null);
                record.setAdvisorName((String) params.get("advisorName"));
                record.setStatus("pending");
            } else {
                record.setStatus("pending_approval");
            }

            // 设置备注信息
            record.setRemark((String) params.get("remark"));

            record.setIsDeleted(0);
            recordService.save(record);

            if (items != null) {
                for (Map<String, Object> item : items) {
                    EquipmentBorrowItem borrowItem = new EquipmentBorrowItem();
                    borrowItem.setRecordId(record.getId());
                    borrowItem.setEquipmentId((Integer) item.get("equipmentId"));
                    borrowItem.setAssetNo((String) item.get("assetNo"));
                    borrowItem.setEquipmentName((String) item.get("equipmentName"));
                    borrowItem.setEquipmentModel((String) item.get("equipmentModel"));
                    // 借用数量
                    Integer qty = item.get("quantity") != null ? (Integer) item.get("quantity") : 1;
                    borrowItem.setQuantity(qty != null && qty > 0 ? qty : 1);
                    borrowItem.setPickupStatus("pending");
                    borrowItem.setReturnStatus("pending");
                    itemService.save(borrowItem);

                    // 校验库存数量
                    Integer equipmentId = borrowItem.getEquipmentId();
                    if (equipmentId != null) {
                        Equipment eq = equipmentService.getById(equipmentId);
                        if (eq != null) {
                            int available = eq.getQuantity() != null ? eq.getQuantity() : 0;
                            if (available < borrowItem.getQuantity()) {
                                return Result.fail("设备「" + eq.getName() + "」库存不足，可用数量：" + available + "，申请数量：" + borrowItem.getQuantity());
                            }
                        }
                    }
                }
            }

            return Result.suc(record);
        } catch (Exception e) {
            logger.error("设备借用申请失败", e);
            return Result.fail("申请失败：" + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result list(@RequestParam(required = false) Integer applicantId) {
        try {
            logger.info("获取设备借用列表，applicantId: {}", applicantId);
            
            LambdaQueryWrapper<EquipmentBorrowRecord> wrapper = new LambdaQueryWrapper<>();
            if (applicantId != null) {
                wrapper.eq(EquipmentBorrowRecord::getApplicantId, applicantId);
            }
            wrapper.eq(EquipmentBorrowRecord::getIsDeleted, 0)
                   .orderByDesc(EquipmentBorrowRecord::getCreateTime);
            
            List<EquipmentBorrowRecord> records = recordService.list(wrapper);
            logger.info("查询到 {} 条记录", records.size());
            
            // 为每条记录添加设备明细
            for (EquipmentBorrowRecord record : records) {
                LambdaQueryWrapper<EquipmentBorrowItem> itemWrapper = new LambdaQueryWrapper<>();
                itemWrapper.eq(EquipmentBorrowItem::getRecordId, record.getId());
                List<EquipmentBorrowItem> items = itemService.list(itemWrapper);
                record.setItems(items);
            }
            
            return Result.suc(records);
        } catch (Exception e) {
            logger.error("获取设备借用列表失败", e);
            return Result.fail("获取列表失败：" + e.getMessage());
        }
    }

    @PostMapping("/adminList")
    public Result adminList(@RequestBody QueryPageParam query) {
        Page<EquipmentBorrowRecord> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<EquipmentBorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EquipmentBorrowRecord::getIsDeleted, 0);

        Map<String, Object> param = query.getParam();
        if (param != null) {
            if (param.get("status") != null && !param.get("status").toString().isEmpty()) {
                wrapper.eq(EquipmentBorrowRecord::getStatus, param.get("status").toString());
            }
            if (param.get("applicantName") != null && !param.get("applicantName").toString().isEmpty()) {
                wrapper.like(EquipmentBorrowRecord::getApplicantName, param.get("applicantName").toString());
            }
        }
        wrapper.orderByDesc(EquipmentBorrowRecord::getCreateTime);
        IPage<EquipmentBorrowRecord> result = recordService.page(page, wrapper);
        return Result.suc(result.getRecords(), result.getTotal());
    }

    @GetMapping("/detail/{id}")
    public Result detail(@PathVariable Integer id) {
        EquipmentBorrowRecord record = recordService.getById(id);
        if (record == null) {
            return Result.fail("记录不存在");
        }
        LambdaQueryWrapper<EquipmentBorrowItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(EquipmentBorrowItem::getRecordId, id);
        List<EquipmentBorrowItem> items = itemService.list(itemWrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("record", record);
        result.put("items", items);
        return Result.suc(result);
    }

    @PostMapping("/advisorList")
    public Result advisorList(@RequestBody QueryPageParam query) {
        Page<EquipmentBorrowRecord> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<EquipmentBorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EquipmentBorrowRecord::getIsDeleted, 0)
               .eq(EquipmentBorrowRecord::getStatus, "pending")
               .eq(EquipmentBorrowRecord::getRequiresAdvisor, 1);

        Map<String, Object> param = query.getParam();
        if (param != null) {
            if (param.get("applicantName") != null && !param.get("applicantName").toString().isEmpty()) {
                wrapper.like(EquipmentBorrowRecord::getApplicantName, param.get("applicantName").toString());
            }
        }
        wrapper.orderByDesc(EquipmentBorrowRecord::getCreateTime);
        IPage<EquipmentBorrowRecord> result = recordService.page(page, wrapper);
        return Result.suc(result.getRecords(), result.getTotal());
    }

    @PostMapping("/advisorApprove")
    @Transactional
    public Result advisorApprove(@RequestBody Map<String, Object> params) {
        Integer recordId = (Integer) params.get("id");
        String approvalStatus = (String) params.get("approvalStatus");
        String remark = (String) params.get("remark");
        Integer approverId = params.get("approverId") != null ? (Integer) params.get("approverId") : null;

        EquipmentBorrowRecord record = recordService.getById(recordId);
        if (record == null || !"pending".equals(record.getStatus()) || record.getRequiresAdvisor() != 1) {
            return Result.fail("无效的审批操作");
        }

        // 只有导师（roleId=1）可以审批，管理员不能替代导师审批
        if (approverId != null) {
            User approver = userService.getById(approverId);
            if (approver != null && approver.getRoleId() != null && approver.getRoleId() == 0) {
                return Result.fail("管理员不能代理导师审批，请使用导师账号登录操作");
            }
        }

        record.setAdvisorApprovalStatus(approvalStatus);
        record.setAdvisorApprovalTime(LocalDateTime.now());
        record.setAdvisorApprovalRemark(remark);

        if ("approved".equals(approvalStatus)) {
            record.setStatus("pending_approval");
        } else {
            record.setStatus("rejected");
        }
        recordService.updateById(record);

        if ("rejected".equals(approvalStatus) && record.getApplicantId() != null) {
            try {
                notificationService.sendBorrowNotification(record.getApplicantId(),
                        "借用申请被导师驳回", "您的设备借用申请(" + record.getApplicationNo() + ")已被导师驳回。原因：" + (remark != null ? remark : "无"), record.getId());
            } catch (Exception e) {
                logger.warn("发送通知失败", e);
            }
        }

        return Result.suc();
    }

    @PostMapping("/adminApprove")
    @Transactional
    public Result adminApprove(@RequestBody Map<String, Object> params) {
        Integer recordId = (Integer) params.get("id");
        String remark = (String) params.get("remark");

        EquipmentBorrowRecord record = recordService.getById(recordId);
        String currentStatus = record.getStatus();
        if (record == null) {
            return Result.fail("申请记录不存在");
        }
        // 管理员只能审批已完成导师审批的申请
        if ("pending".equals(currentStatus)) {
            return Result.fail("该申请需要导师先审批，管理员暂不能审批");
        }
        if (!"pending_approval".equals(currentStatus)) {
            return Result.fail("无效的审批操作，当前状态：" + currentStatus);
        }

        record.setAdminApproverId((Integer) params.get("approverId"));
        record.setAdminApproverName((String) params.get("approverName"));
        record.setAdminApprovalTime(LocalDateTime.now());
        record.setAdminApprovalRemark(remark);
        record.setStatus("approved");

        // 支持管理员修改预计归还时间
        Object retObj = params.get("adjustedReturnTime");
        if (retObj != null && !retObj.toString().isEmpty()) {
            record.setExpectedReturnTime(LocalDateTime.parse(retObj.toString().replace(" ", "T")));
        }

        recordService.updateById(record);

        LambdaQueryWrapper<EquipmentBorrowItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(EquipmentBorrowItem::getRecordId, recordId);
        List<EquipmentBorrowItem> items = itemService.list(itemWrapper);

        // 支持管理员调整设备数量（移除部分设备）
        @SuppressWarnings("unchecked")
        List<Integer> approvedItemIds = (List<Integer>) params.get("approvedItemIds");
        if (approvedItemIds != null && !approvedItemIds.isEmpty()) {
            for (EquipmentBorrowItem item : items) {
                if (!approvedItemIds.contains(item.getId())) {
                    itemService.removeById(item.getId());
                }
            }
            // 重新加载剩余设备
            items = itemService.list(itemWrapper);
            record.setEquipmentCount(items.size());
            recordService.updateById(record);
        }

        for (EquipmentBorrowItem item : items) {
            Equipment eq = equipmentService.getById(item.getEquipmentId());
            if (eq != null) {
                int borrowedQty = item.getQuantity() != null ? item.getQuantity() : 1;
                int currentQty = eq.getQuantity() != null ? eq.getQuantity() : 0;
                int remaining = currentQty - borrowedQty;
                eq.setQuantity(Math.max(0, remaining));
                // 库存为0时标记为已预约，否则保持可用
                if (remaining <= 0) {
                    eq.setStatus(2);
                }
                equipmentService.updateById(eq);
                syncEquipmentManagement(eq);
            }
        }

        if (record.getApplicantId() != null) {
            try {
                notificationService.sendBorrowNotification(record.getApplicantId(),
                        "借用申请已通过", "您的设备借用申请(" + record.getApplicationNo() + ")已通过审批，请前往领取设备。", record.getId());
            } catch (Exception e) {
                logger.warn("发送通知失败", e);
            }
        }

        return Result.suc();
    }

    @PostMapping("/adminReject")
    @Transactional
    public Result adminReject(@RequestBody Map<String, Object> params) {
        Integer recordId = (Integer) params.get("id");
        String remark = (String) params.get("remark");

        EquipmentBorrowRecord record = recordService.getById(recordId);
        String currentStatus = record.getStatus();
        if (record == null) {
            return Result.fail("申请记录不存在");
        }
        if ("pending".equals(currentStatus)) {
            return Result.fail("该申请需要导师先审批，管理员暂不能驳回");
        }
        if (!"pending_approval".equals(currentStatus)) {
            return Result.fail("无效的审批操作，当前状态：" + currentStatus);
        }

        record.setAdminApproverId((Integer) params.get("approverId"));
        record.setAdminApproverName((String) params.get("approverName"));
        record.setAdminApprovalTime(LocalDateTime.now());
        record.setAdminApprovalRemark(remark);
        record.setStatus("rejected");
        recordService.updateById(record);

        if (record.getApplicantId() != null) {
            try {
                notificationService.sendBorrowNotification(record.getApplicantId(),
                        "借用申请被驳回", "您的设备借用申请(" + record.getApplicationNo() + ")已被驳回。原因：" + (remark != null ? remark : "无"), record.getId());
            } catch (Exception e) {
                logger.warn("发送通知失败", e);
            }
        }

        return Result.suc();
    }

    @PostMapping("/pickup")
    @Transactional
    public Result pickup(@RequestBody Map<String, Object> params) {
        Integer recordId = (Integer) params.get("id");
        String assetNo = (String) params.get("assetNo");
        String receiverName = (String) params.get("receiverName");

        EquipmentBorrowRecord record = recordService.getById(recordId);
        if (record == null || !"approved".equals(record.getStatus())) {
            return Result.fail("无效的领取操作");
        }

        LambdaQueryWrapper<EquipmentBorrowItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(EquipmentBorrowItem::getRecordId, recordId);
        List<EquipmentBorrowItem> items = itemService.list(itemWrapper);

        if (assetNo != null && !assetNo.isEmpty()) {
            boolean found = items.stream().anyMatch(i -> assetNo.equals(i.getAssetNo()));
            if (!found) {
                return Result.fail("资产编号 " + assetNo + " 不在本次借用清单中");
            }
            for (EquipmentBorrowItem item : items) {
                if (assetNo.equals(item.getAssetNo())) {
                    item.setPickupStatus("picked_up");
                    item.setPickupTime(LocalDateTime.now());
                    itemService.updateById(item);

                    Equipment eq = equipmentService.getById(item.getEquipmentId());
                    if (eq != null) {
                        eq.setStatus(3);
                        equipmentService.updateById(eq);
                        syncEquipmentManagement(eq);
                    }
                    break;
                }
            }
        } else {
            for (EquipmentBorrowItem item : items) {
                item.setPickupStatus("picked_up");
                item.setPickupTime(LocalDateTime.now());
                itemService.updateById(item);

                Equipment eq = equipmentService.getById(item.getEquipmentId());
                if (eq != null) {
                    eq.setStatus(3);
                    equipmentService.updateById(eq);
                    syncEquipmentManagement(eq);
                }
            }
        }

        boolean allPickedUp = itemService.list(itemWrapper).stream()
                .allMatch(i -> "picked_up".equals(i.getPickupStatus()));
        if (allPickedUp) {
            record.setStatus("using");
            record.setReceiverName(receiverName);
            record.setReceiveTime(LocalDateTime.now());
            recordService.updateById(record);
        }

        return Result.suc();
    }

    @PostMapping("/return")
    @Transactional
    public Result returnEquipment(@RequestBody Map<String, Object> params) {
        Integer recordId = (Integer) params.get("id");
        String returnConfirmer = (String) params.get("returnConfirmer");
        String overallRemark = (String) params.get("remark");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> itemResults = (List<Map<String, Object>>) params.get("items");

        EquipmentBorrowRecord record = recordService.getById(recordId);
        if (record == null || !"picked_up".equals(record.getStatus())) {
            return Result.fail("无效的归还操作");
        }

        int damagedCount = 0;
        int missingCount = 0;

        if (itemResults != null) {
            for (Map<String, Object> ir : itemResults) {
                Integer itemId = (Integer) ir.get("itemId");
                String inspectionStatus = (String) ir.get("inspectionStatus");
                String inspectionRemark = (String) ir.get("inspectionRemark");

                EquipmentBorrowItem item = itemService.getById(itemId);
                if (item == null) continue;

                item.setReturnStatus("returned");
                item.setReturnTime(LocalDateTime.now());
                item.setInspectionStatus(inspectionStatus);
                item.setInspectionRemark(inspectionRemark);
                itemService.updateById(item);

                Equipment eq = equipmentService.getById(item.getEquipmentId());
                if (eq != null) {
                    int borrowedQty = item.getQuantity() != null ? item.getQuantity() : 1;
                    if ("intact".equals(inspectionStatus)) {
                        // 完好归还，恢复库存
                        eq.setQuantity((eq.getQuantity() != null ? eq.getQuantity() : 0) + borrowedQty);
                        eq.setStatus(0);
                    } else if ("damaged".equals(inspectionStatus)) {
                        // 损坏，恢复库存但状态标记为待维修
                        eq.setQuantity((eq.getQuantity() != null ? eq.getQuantity() : 0) + borrowedQty);
                        eq.setStatus(1);
                        damagedCount++;
                    } else if ("missing".equals(inspectionStatus)) {
                        // 丢失，不恢复库存
                        eq.setStatus(6);
                        missingCount++;
                    }
                    equipmentService.updateById(eq);
                    syncEquipmentManagement(eq);
                }
            }
        }

        record.setStatus("returned");
        record.setReturnConfirmer(returnConfirmer);
        record.setReturnConfirmTime(LocalDateTime.now());
        record.setActualReturnTime(LocalDateTime.now());
        record.setInspectionRemark(overallRemark);

        if (damagedCount > 0 && missingCount > 0) {
            record.setInspectionResult("mixed");
        } else if (damagedCount > 0) {
            record.setInspectionResult("damaged");
        } else if (missingCount > 0) {
            record.setInspectionResult("missing");
        } else {
            record.setInspectionResult("intact");
        }

        recordService.updateById(record);

        if (record.getApplicantId() != null) {
            try {
                String resultText = "完好";
                if (damagedCount > 0 || missingCount > 0) {
                    resultText = "设备存在问题(损坏:" + damagedCount + " 缺件:" + missingCount + ")";
                }
                notificationService.sendBorrowNotification(record.getApplicantId(),
                        "设备归还完成", "您的设备借用(" + record.getApplicationNo() + ")已归还，验收结果：" + resultText, record.getId());
            } catch (Exception e) {
                logger.warn("发送通知失败", e);
            }
        }

        return Result.suc();
    }

    @PostMapping("/renew")
    public Result renew(@RequestBody Map<String, Object> params) {
        Integer recordId = (Integer) params.get("id");
        String newExpectedReturnTime = (String) params.get("renewalExpectedReturnTime");
        String reason = (String) params.get("reason");

        EquipmentBorrowRecord record = recordService.getById(recordId);
        if (record == null || !"picked_up".equals(record.getStatus())) {
            return Result.fail("当前状态不允许续借");
        }

        record.setRenewalApplyTime(LocalDateTime.now());
        record.setRenewalExpectedReturnTime(LocalDateTime.parse(newExpectedReturnTime.toString().replace(" ", "T")));
        record.setRenewalApprovalStatus("pending");
        record.setRenewalApprovalRemark(reason);
        recordService.updateById(record);

        return Result.suc();
    }

    @PostMapping("/approveRenewal")
    public Result approveRenewal(@RequestBody Map<String, Object> params) {
        Integer recordId = (Integer) params.get("id");
        String approvalStatus = (String) params.get("approvalStatus");
        String remark = (String) params.get("remark");

        EquipmentBorrowRecord record = recordService.getById(recordId);
        if (record == null || !"pending".equals(record.getRenewalApprovalStatus())) {
            return Result.fail("无效的续借审批操作");
        }

        if ("approved".equals(approvalStatus)) {
            record.setExpectedReturnTime(record.getRenewalExpectedReturnTime());
            record.setRenewalApprovalStatus("approved");
            record.setOverdueFlag(0);
            record.setOverdueDays(0);
        } else {
            record.setRenewalApprovalStatus("rejected");
        }
        record.setRenewalApprovalRemark(remark);
        recordService.updateById(record);

        if (record.getApplicantId() != null) {
            try {
                String title = "approved".equals(approvalStatus) ? "续借申请已通过" : "续借申请被驳回";
                notificationService.sendBorrowNotification(record.getApplicantId(), title,
                        "您的设备续借申请(" + record.getApplicationNo() + ")" +
                                ("approved".equals(approvalStatus) ? "已通过" : "被驳回，原因：" + (remark != null ? remark : "无")),
                        record.getId());
            } catch (Exception e) {
                logger.warn("发送通知失败", e);
            }
        }

        return Result.suc();
    }

    @PostMapping("/cancel/{id}")
    @Transactional
    public Result cancel(@PathVariable Integer id) {
        EquipmentBorrowRecord record = recordService.getById(id);
        if (record == null) return Result.fail("记录不存在");

        String status = record.getStatus();
        if (!"pending".equals(status) && !"pending_advisor".equals(status) && !"pending_approval".equals(status) && !"approved".equals(status)) {
            return Result.fail("当前状态不允许取消");
        }

        if ("approved".equals(status)) {
            LambdaQueryWrapper<EquipmentBorrowItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(EquipmentBorrowItem::getRecordId, id);
            List<EquipmentBorrowItem> items = itemService.list(itemWrapper);
            for (EquipmentBorrowItem item : items) {
                Equipment eq = equipmentService.getById(item.getEquipmentId());
                if (eq != null) {
                    // 恢复库存数量
                    int borrowedQty = item.getQuantity() != null ? item.getQuantity() : 1;
                    int currentQty = eq.getQuantity() != null ? eq.getQuantity() : 0;
                    eq.setQuantity(currentQty + borrowedQty);
                    if (eq.getQuantity() > 0 && eq.getStatus() == 2) {
                        eq.setStatus(0);
                    }
                    equipmentService.updateById(eq);
                    syncEquipmentManagement(eq);
                }
            }
        }

        record.setStatus("cancelled");
        recordService.updateById(record);

        return Result.suc();
    }

    private synchronized String generateApplicationNo() {
        String prefix = "BR" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        LambdaQueryWrapper<EquipmentBorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(EquipmentBorrowRecord::getApplicationNo, prefix)
               .orderByDesc(EquipmentBorrowRecord::getApplicationNo)
               .last("LIMIT 1");
        EquipmentBorrowRecord last = recordService.getOne(wrapper);
        int seq = 1;
        if (last != null && last.getApplicationNo().length() == prefix.length() + 3) {
            try {
                seq = Integer.parseInt(last.getApplicationNo().substring(prefix.length())) + 1;
            } catch (NumberFormatException ignored) {}
        }
        return prefix + String.format("%03d", seq);
    }

    private void syncEquipmentManagement(Equipment eq) {
        LambdaQueryWrapper<EquipmentManagement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EquipmentManagement::getAssetNo, eq.getAssetNo());
        List<EquipmentManagement> list = equipmentManagementService.list(wrapper);
        for (EquipmentManagement em : list) {
            em.setStatus(eq.getStatus());
            em.setQuantity(eq.getQuantity());
            em.setLocation(eq.getLocation());
            em.setResponsiblePerson(eq.getResponsiblePerson());
            equipmentManagementService.updateById(em);
        }
    }

    @PostMapping("/sendReminder/{id}")
    public Result sendReminder(@PathVariable Integer id) {
        EquipmentBorrowRecord record = recordService.getById(id);
        if (record == null) return Result.fail("记录不存在");
        if (record.getApplicantId() != null) {
            try {
                notificationService.sendBorrowNotification(record.getApplicantId(),
                        "设备归还提醒", "您借用的设备(" + record.getApplicationNo() + ")请尽快归还。预计归还时间：" +
                                (record.getExpectedReturnTime() != null ? record.getExpectedReturnTime().toString() : "无") +
                                "，已逾期" + record.getOverdueDays() + "天。", record.getId());
            } catch (Exception e) {
                logger.warn("发送通知失败", e);
            }
        }
        return Result.suc();
    }
}
