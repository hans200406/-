package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.common.Result;
import com.wms.entity.Consumable;
import com.wms.entity.ConsumableInbound;
import com.wms.entity.ConsumableOutbound;
import com.wms.service.ConsumableService;
import com.wms.service.ConsumableInboundService;
import com.wms.service.ConsumableOutboundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/consumableStatistics")
public class ConsumableStatisticsController {

    @Autowired
    private ConsumableService consumableService;
    @Autowired
    private ConsumableInboundService inboundService;
    @Autowired
    private ConsumableOutboundService outboundService;

    /**
     * 汇总统计卡片
     */
    @GetMapping("/summary")
    public Result summary() {
        LambdaQueryWrapper<Consumable> all = new LambdaQueryWrapper<>();
        all.eq(Consumable::getIsDeleted, 0);
        List<Consumable> list = consumableService.list(all);

        long totalTypes = list.size();
        int totalStock = list.stream().mapToInt(c -> c.getCurrentStock() != null ? c.getCurrentStock() : 0).sum();

        long lowStockCount = list.stream()
                .filter(c -> c.getCurrentStock() != null && c.getSafetyStock() != null
                        && c.getSafetyStock() > 0 && c.getCurrentStock() <= c.getSafetyStock())
                .count();

        BigDecimal totalValue = list.stream()
                .map(c -> {
                    BigDecimal price = c.getPrice() != null ? c.getPrice() : BigDecimal.ZERO;
                    int stock = c.getCurrentStock() != null ? c.getCurrentStock() : 0;
                    return price.multiply(BigDecimal.valueOf(stock));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 本月领用次数
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LambdaQueryWrapper<ConsumableOutbound> outWrapper = new LambdaQueryWrapper<>();
        outWrapper.ge(ConsumableOutbound::getCreateTime, monthStart);
        long monthlyOutboundCount = outboundService.count(outWrapper);

        // 本月入库次数
        LambdaQueryWrapper<ConsumableInbound> inWrapper = new LambdaQueryWrapper<>();
        inWrapper.ge(ConsumableInbound::getCreateTime, monthStart);
        long monthlyInboundCount = inboundService.count(inWrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("totalTypes", totalTypes);
        result.put("totalStock", totalStock);
        result.put("lowStockCount", lowStockCount);
        result.put("totalValue", totalValue);
        result.put("monthlyOutboundCount", monthlyOutboundCount);
        result.put("monthlyInboundCount", monthlyInboundCount);
        return Result.suc(result);
    }

    /**
     * 分类占比
     */
    @GetMapping("/categoryRatio")
    public Result categoryRatio() {
        LambdaQueryWrapper<Consumable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consumable::getIsDeleted, 0);
        List<Consumable> all = consumableService.list(wrapper);

        long total = all.size();
        Map<String, Long> byCategory = all.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getCategory() != null && !c.getCategory().isEmpty() ? c.getCategory() : "未分类",
                        Collectors.counting()));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Long> entry : byCategory.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", entry.getKey());
            item.put("value", entry.getValue());
            item.put("ratio", total > 0
                    ? BigDecimal.valueOf(entry.getValue() * 100.0 / total).setScale(1, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO);
            result.add(item);
        }
        result.sort((a, b) -> Long.compare((Long) b.get("value"), (Long) a.get("value")));
        return Result.suc(result);
    }

    /**
     * 各分类库存统计
     */
    @GetMapping("/inventoryByCategory")
    public Result inventoryByCategory() {
        LambdaQueryWrapper<Consumable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consumable::getIsDeleted, 0);
        List<Consumable> all = consumableService.list(wrapper);

        Map<String, List<Consumable>> byCategory = all.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getCategory() != null && !c.getCategory().isEmpty() ? c.getCategory() : "未分类"));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<Consumable>> entry : byCategory.entrySet()) {
            int stock = entry.getValue().stream().mapToInt(c -> c.getCurrentStock() != null ? c.getCurrentStock() : 0).sum();
            Map<String, Object> item = new HashMap<>();
            item.put("category", entry.getKey());
            item.put("totalStock", stock);
            item.put("typeCount", entry.getValue().size());
            result.add(item);
        }
        result.sort((a, b) -> Integer.compare((int) b.get("totalStock"), (int) a.get("totalStock")));
        return Result.suc(result);
    }

    /**
     * 低库存预警列表
     */
    @GetMapping("/lowStockAlerts")
    public Result lowStockAlerts() {
        LambdaQueryWrapper<Consumable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consumable::getIsDeleted, 0)
               .eq(Consumable::getStatus, 0)
               .apply("current_stock <= safety_stock AND safety_stock > 0");
        List<Consumable> list = consumableService.list(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Consumable c : list) {
            Map<String, Object> item = new HashMap<>();
            item.put("code", c.getCode());
            item.put("name", c.getName());
            item.put("currentStock", c.getCurrentStock());
            item.put("safetyStock", c.getSafetyStock());
            item.put("shortage", c.getSafetyStock() - c.getCurrentStock());
            item.put("unit", c.getUnit());
            item.put("location", c.getLocation());
            result.add(item);
        }
        return Result.suc(result);
    }

    /**
     * 近12个月出入库趋势
     */
    @GetMapping("/monthlyTrend")
    public Result monthlyTrend() {
        List<Map<String, Object>> result = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM");

        for (int i = 11; i >= 0; i--) {
            LocalDate month = LocalDate.now().minusMonths(i);
            String label = month.format(fmt);
            LocalDateTime start = month.withDayOfMonth(1).atStartOfDay();
            LocalDateTime end = month.plusMonths(1).withDayOfMonth(1).atStartOfDay();

            LambdaQueryWrapper<ConsumableInbound> inWrapper = new LambdaQueryWrapper<>();
            inWrapper.between(ConsumableInbound::getCreateTime, start, end);
            long inboundCount = inboundService.count(inWrapper);

            LambdaQueryWrapper<ConsumableOutbound> outWrapper = new LambdaQueryWrapper<>();
            outWrapper.between(ConsumableOutbound::getCreateTime, start, end);
            outWrapper.eq(ConsumableOutbound::getStatus, "fulfilled");
            long outboundCount = outboundService.count(outWrapper);

            Map<String, Object> item = new HashMap<>();
            item.put("month", label);
            item.put("inbound", inboundCount);
            item.put("outbound", outboundCount);
            result.add(item);
        }
        return Result.suc(result);
    }

    /**
     * 最近入库记录
     */
    @GetMapping("/recentInbound")
    public Result recentInbound() {
        LambdaQueryWrapper<ConsumableInbound> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ConsumableInbound::getCreateTime);
        wrapper.last("LIMIT 10");
        List<ConsumableInbound> list = inboundService.list(wrapper);

        // 获取耗材名称映射
        Set<Integer> ids = list.stream().map(ConsumableInbound::getConsumableId).collect(Collectors.toSet());
        Map<Integer, String> nameMap = new HashMap<>();
        if (!ids.isEmpty()) {
            consumableService.listByIds(ids).forEach(c -> nameMap.put(c.getId(), c.getName()));
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (ConsumableInbound in : list) {
            Map<String, Object> item = new HashMap<>();
            item.put("inboundNo", in.getInboundNo());
            item.put("consumableName", nameMap.getOrDefault(in.getConsumableId(), "未知"));
            item.put("quantity", in.getQuantity());
            item.put("supplier", in.getSupplier());
            item.put("operator", in.getOperator());
            item.put("createTime", in.getCreateTime() != null ? in.getCreateTime().toString() : null);
            result.add(item);
        }
        return Result.suc(result);
    }

    /**
     * 最近出库记录
     */
    @GetMapping("/recentOutbound")
    public Result recentOutbound() {
        LambdaQueryWrapper<ConsumableOutbound> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConsumableOutbound::getStatus, "fulfilled");
        wrapper.orderByDesc(ConsumableOutbound::getCreateTime);
        wrapper.last("LIMIT 10");
        List<ConsumableOutbound> list = outboundService.list(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (ConsumableOutbound out : list) {
            Map<String, Object> item = new HashMap<>();
            item.put("outboundNo", out.getOutboundNo());
            item.put("applicantName", out.getApplicantName());
            item.put("department", out.getDepartment());
            item.put("purpose", out.getPurpose());
            item.put("items", out.getItems());
            item.put("createTime", out.getCreateTime() != null ? out.getCreateTime().toString() : null);
            result.add(item);
        }
        return Result.suc(result);
    }
}
