package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.common.Result;
import com.wms.entity.Equipment;
import com.wms.entity.EquipmentBorrowItem;
import com.wms.entity.EquipmentBorrowRecord;
import com.wms.service.EquipmentBorrowItemService;
import com.wms.service.EquipmentBorrowRecordService;
import com.wms.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/equipmentStatistics")
public class EquipmentStatisticsController {

    @Autowired
    private EquipmentService equipmentService;
    @Autowired
    private EquipmentBorrowRecordService recordService;
    @Autowired
    private EquipmentBorrowItemService itemService;

    private static final Map<Integer, String> STATUS_LABEL = Map.of(
            0, "在库可用", 1, "在库待维修", 2, "在库已预约",
            3, "借出", 4, "送修", 5, "报废", 6, "丢失");

    @GetMapping("/categorySummary")
    public Result categorySummary() {
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Equipment::getIsDeleted, 0);
        List<Equipment> all = equipmentService.list(wrapper);

        long totalCount = all.size();
        BigDecimal totalValue = all.stream()
                .map(e -> e.getPrice() != null ? e.getPrice() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, List<Equipment>> byCategory = all.stream()
                .collect(Collectors.groupingBy(e -> e.getCategory() != null && !e.getCategory().isEmpty()
                        ? e.getCategory() : "未分类"));

        List<Map<String, Object>> categoryBreakdown = new ArrayList<>();
        for (Map.Entry<String, List<Equipment>> entry : byCategory.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("category", entry.getKey());
            item.put("count", entry.getValue().size());
            item.put("totalPrice", entry.getValue().stream()
                    .map(e -> e.getPrice() != null ? e.getPrice() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            item.put("percent", totalCount > 0
                    ? BigDecimal.valueOf(entry.getValue().size() * 100.0 / totalCount).setScale(1, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO);
            categoryBreakdown.add(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", totalCount);
        result.put("totalValue", totalValue);
        result.put("categoryBreakdown", categoryBreakdown);
        return Result.suc(result);
    }

    @GetMapping("/statusDistribution")
    public Result statusDistribution() {
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Equipment::getIsDeleted, 0);
        List<Equipment> all = equipmentService.list(wrapper);

        Map<Integer, Long> statusCount = all.stream()
                .collect(Collectors.groupingBy(e -> e.getStatus() != null ? e.getStatus() : 0, Collectors.counting()));

        List<Map<String, Object>> result = new ArrayList<>();
        for (int s = 0; s <= 6; s++) {
            Map<String, Object> item = new HashMap<>();
            item.put("status", s);
            item.put("statusLabel", STATUS_LABEL.getOrDefault(s, "未知"));
            item.put("count", statusCount.getOrDefault(s, 0L));
            result.add(item);
        }
        return Result.suc(result);
    }

    @GetMapping("/borrowLedger")
    public Result borrowLedger() {
        LambdaQueryWrapper<EquipmentBorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EquipmentBorrowRecord::getIsDeleted, 0)
               .orderByDesc(EquipmentBorrowRecord::getCreateTime);
        List<EquipmentBorrowRecord> records = recordService.list(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (EquipmentBorrowRecord rec : records) {
            Map<String, Object> row = new HashMap<>();
            row.put("applicationNo", rec.getApplicationNo());
            row.put("applicantName", rec.getApplicantName());
            row.put("purpose", rec.getPurpose());
            row.put("status", rec.getStatus());
            row.put("createTime", rec.getCreateTime());
            row.put("receiveTime", rec.getReceiveTime());
            row.put("expectedReturnTime", rec.getExpectedReturnTime());
            row.put("actualReturnTime", rec.getActualReturnTime());
            row.put("returnConfirmTime", rec.getReturnConfirmTime());
            row.put("inspectionResult", rec.getInspectionResult());
            row.put("overdueFlag", rec.getOverdueFlag());
            row.put("overdueDays", rec.getOverdueDays());

            LambdaQueryWrapper<EquipmentBorrowItem> iw = new LambdaQueryWrapper<>();
            iw.eq(EquipmentBorrowItem::getRecordId, rec.getId());
            List<EquipmentBorrowItem> items = itemService.list(iw);
            row.put("equipmentNames", items.stream()
                    .map(i -> i.getEquipmentName() != null ? i.getEquipmentName() : i.getAssetNo())
                    .collect(Collectors.joining(", ")));
            row.put("equipmentCount", items.size());
            row.put("items", items);
            result.add(row);
        }
        return Result.suc(result);
    }

    @GetMapping("/overdueList")
    public Result overdueList() {
        LambdaQueryWrapper<EquipmentBorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EquipmentBorrowRecord::getIsDeleted, 0)
               .eq(EquipmentBorrowRecord::getOverdueFlag, 1)
               .orderByDesc(EquipmentBorrowRecord::getOverdueDays);
        List<EquipmentBorrowRecord> records = recordService.list(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (EquipmentBorrowRecord rec : records) {
            Map<String, Object> row = new HashMap<>();
            row.put("applicationNo", rec.getApplicationNo());
            row.put("applicantName", rec.getApplicantName());
            row.put("applicantPhone", rec.getApplicantPhone());
            row.put("expectedReturnTime", rec.getExpectedReturnTime());
            row.put("overdueDays", rec.getOverdueDays());
            row.put("purpose", rec.getPurpose());
            row.put("useLocation", rec.getUseLocation());

            LambdaQueryWrapper<EquipmentBorrowItem> iw = new LambdaQueryWrapper<>();
            iw.eq(EquipmentBorrowItem::getRecordId, rec.getId());
            List<EquipmentBorrowItem> items = itemService.list(iw);
            row.put("equipmentNames", items.stream()
                    .map(i -> i.getEquipmentName() != null ? i.getEquipmentName() : i.getAssetNo())
                    .collect(Collectors.joining(", ")));
            result.add(row);
        }
        return Result.suc(result);
    }

    @GetMapping("/usageRate")
    public Result usageRate() {
        LambdaQueryWrapper<EquipmentBorrowItem> iw = new LambdaQueryWrapper<>();
        iw.isNotNull(EquipmentBorrowItem::getPickupTime);
        List<EquipmentBorrowItem> items = itemService.list(iw);

        Map<String, Long> equipmentBorrowSeconds = new HashMap<>();
        Map<String, String> equipmentNameMap = new HashMap<>();

        for (EquipmentBorrowItem item : items) {
            EquipmentBorrowRecord rec = recordService.getById(item.getRecordId());
            if (rec == null) continue;

            String key = item.getAssetNo() != null ? item.getAssetNo() : String.valueOf(item.getEquipmentId());
            String name = item.getEquipmentName() != null ? item.getEquipmentName() : key;
            equipmentNameMap.put(key, name);

            LocalDateTime start = item.getPickupTime();
            LocalDateTime end = item.getReturnTime() != null ? item.getReturnTime() : LocalDateTime.now();
            long seconds = ChronoUnit.SECONDS.between(start, end);
            equipmentBorrowSeconds.merge(key, seconds, Long::sum);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Long> entry : equipmentBorrowSeconds.entrySet()) {
            Map<String, Object> row = new HashMap<>();
            row.put("assetNo", entry.getKey());
            row.put("equipmentName", equipmentNameMap.getOrDefault(entry.getKey(), entry.getKey()));
            long totalHours = entry.getValue() / 3600;
            row.put("totalBorrowHours", totalHours);
            row.put("totalBorrowDays", BigDecimal.valueOf(totalHours / 24.0).setScale(1, RoundingMode.HALF_UP));
            long borrowCount = items.stream()
                    .filter(i -> entry.getKey().equals(i.getAssetNo()) || entry.getKey().equals(String.valueOf(i.getEquipmentId())))
                    .count();
            row.put("borrowCount", borrowCount);
            result.add(row);
        }
        result.sort((a, b) -> Long.compare((Long) b.get("totalBorrowHours"), (Long) a.get("totalBorrowHours")));
        return Result.suc(result);
    }

    @GetMapping("/repairStatistics")
    public Result repairStatistics() {
        LambdaQueryWrapper<Equipment> repairWrapper = new LambdaQueryWrapper<>();
        repairWrapper.eq(Equipment::getIsDeleted, 0).in(Equipment::getStatus, List.of(1, 4));
        List<Equipment> repairing = equipmentService.list(repairWrapper);

        Map<String, List<Equipment>> byCategory = repairing.stream()
                .collect(Collectors.groupingBy(e -> e.getCategory() != null && !e.getCategory().isEmpty()
                        ? e.getCategory() : "未分类"));

        List<Map<String, Object>> categoryRepair = new ArrayList<>();
        for (Map.Entry<String, List<Equipment>> entry : byCategory.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("category", entry.getKey());
            item.put("count", entry.getValue().size());
            categoryRepair.add(item);
        }

        LambdaQueryWrapper<EquipmentBorrowItem> damagedWrapper = new LambdaQueryWrapper<>();
        damagedWrapper.eq(EquipmentBorrowItem::getInspectionStatus, "damaged");
        long historyDamaged = itemService.count(damagedWrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("inRepairCount", (long) repairing.size());
        result.put("historyDamagedCount", historyDamaged);
        result.put("categoryBreakdown", categoryRepair);
        result.put("repairingEquipment", repairing);
        return Result.suc(result);
    }
}
