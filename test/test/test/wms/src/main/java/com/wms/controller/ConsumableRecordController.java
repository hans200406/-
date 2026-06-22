package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.QueryPageParam;
import com.wms.common.Result;
import com.wms.entity.Consumable;
import com.wms.entity.ConsumableInbound;
import com.wms.entity.ConsumableOutbound;
import com.wms.service.ConsumableInboundService;
import com.wms.service.ConsumableOutboundService;
import com.wms.service.ConsumableService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/consumableRecord")
public class ConsumableRecordController {

    @Autowired
    private ConsumableInboundService inboundService;
    @Autowired
    private ConsumableOutboundService outboundService;
    @Autowired
    private ConsumableService consumableService;

    private static final Logger log = LoggerFactory.getLogger(ConsumableRecordController.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    // ==================== 入库 ====================

    @PostMapping("/inbound/listPage")
    public Result inboundListPage(@RequestBody QueryPageParam query) {
        Page<ConsumableInbound> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<ConsumableInbound> wrapper = new LambdaQueryWrapper<>();

        if (query.getParam() != null) {
            String inboundNo = getString(query.getParam(), "inboundNo");
            String consumableId = getString(query.getParam(), "consumableId");
            String startDate = getString(query.getParam(), "startDate");
            String endDate = getString(query.getParam(), "endDate");

            if (StringUtils.isNotBlank(inboundNo)) wrapper.like(ConsumableInbound::getInboundNo, inboundNo);
            if (StringUtils.isNotBlank(consumableId)) wrapper.eq(ConsumableInbound::getConsumableId, consumableId);
            if (StringUtils.isNotBlank(startDate)) wrapper.ge(ConsumableInbound::getCreateTime, startDate + " 00:00:00");
            if (StringUtils.isNotBlank(endDate)) wrapper.le(ConsumableInbound::getCreateTime, endDate + " 23:59:59");
        }

        wrapper.orderByDesc(ConsumableInbound::getCreateTime);
        IPage<ConsumableInbound> result = inboundService.page(page, wrapper);

        // enrich with consumable names
        Map<Integer, String> nameMap = new HashMap<>();
        for (ConsumableInbound ci : result.getRecords()) {
            if (!nameMap.containsKey(ci.getConsumableId())) {
                Consumable c = consumableService.getById(ci.getConsumableId());
                nameMap.put(ci.getConsumableId(), c != null ? c.getName() : "未知");
            }
        }

        Map<String, Object> res = new HashMap<>();
        res.put("records", result.getRecords());
        res.put("consumableNames", nameMap);
        return Result.suc(res, result.getTotal());
    }

    @PostMapping("/inbound/save")
    @Transactional
    public Result inboundSave(@RequestBody ConsumableInbound inbound) {
        if (inbound.getConsumableId() == null) return Result.fail("请选择耗材");
        if (inbound.getQuantity() == null || inbound.getQuantity() <= 0) return Result.fail("入库数量必须大于0");

        // generate inbound_no
        String prefix = "IN" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        LambdaQueryWrapper<ConsumableInbound> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(ConsumableInbound::getInboundNo, prefix)
               .orderByDesc(ConsumableInbound::getInboundNo)
               .last("LIMIT 1");
        ConsumableInbound last = inboundService.getOne(wrapper);
        int seq = 1;
        if (last != null && last.getInboundNo() != null
                && last.getInboundNo().length() == prefix.length() + 3) {
            try {
                seq = Integer.parseInt(last.getInboundNo().substring(prefix.length())) + 1;
            } catch (NumberFormatException ignored) {}
        }
        inbound.setInboundNo(prefix + String.format("%03d", seq));

        if (inbound.getUnitPrice() != null && inbound.getQuantity() != null) {
            inbound.setUnitPrice(inbound.getUnitPrice());
        }
        inbound.setCreateTime(LocalDateTime.now());

        boolean saved = inboundService.save(inbound);
        if (saved) {
            Consumable c = consumableService.getById(inbound.getConsumableId());
            if (c != null) {
                c.setCurrentStock(c.getCurrentStock() + inbound.getQuantity());
                c.setUpdateTime(LocalDateTime.now());
                consumableService.updateById(c);
            }
            return Result.suc();
        }
        return Result.fail();
    }

    // ==================== 领用 ====================

    @GetMapping("/outbound/list")
    public Result outboundList() {
        LambdaQueryWrapper<Consumable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consumable::getIsDeleted, 0)
               .eq(Consumable::getStatus, 0)
               .gt(Consumable::getCurrentStock, 0);
        return Result.suc(consumableService.list(wrapper));
    }

    @PostMapping("/outbound/apply")
    @Transactional
    public Result outboundApply(@RequestBody Map<String, Object> params) {
        ConsumableOutbound record = new ConsumableOutbound();
        record.setApplicantName((String) params.get("applicantName"));
        record.setApplicantPhone((String) params.get("applicantPhone"));
        record.setPurpose((String) params.get("purpose"));
        record.setDepartment((String) params.get("department"));
        record.setAdvisorName((String) params.get("advisorName"));
        record.setRemark((String) params.get("remark"));
        if (params.get("applicantId") != null) {
            record.setApplicantId((Integer) params.get("applicantId"));
        }

        // items JSON - 需要将数组序列化为JSON字符串
        Object itemsObj = params.get("items");
        if (itemsObj != null) {
            try {
                String itemsJson = new ObjectMapper().writeValueAsString(itemsObj);
                record.setItems(itemsJson);
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize items: {}", e.getMessage());
                return Result.fail("数据格式错误");
            }
        }

        // generate outbound_no
        String prefix = "OUT" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        LambdaQueryWrapper<ConsumableOutbound> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(ConsumableOutbound::getOutboundNo, prefix)
               .orderByDesc(ConsumableOutbound::getOutboundNo)
               .last("LIMIT 1");
        ConsumableOutbound last = outboundService.getOne(wrapper);
        int seq = 1;
        if (last != null && last.getOutboundNo() != null
                && last.getOutboundNo().length() == prefix.length() + 3) {
            try {
                seq = Integer.parseInt(last.getOutboundNo().substring(prefix.length())) + 1;
            } catch (NumberFormatException ignored) {}
        }
        record.setOutboundNo(prefix + String.format("%03d", seq));
        record.setStatus("pending_approval");
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        outboundService.save(record);

        return Result.suc(record);
    }

    @GetMapping("/outbound/myList")
    public Result outboundMyList(@RequestParam Integer applicantId) {
        LambdaQueryWrapper<ConsumableOutbound> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConsumableOutbound::getApplicantId, applicantId)
               .orderByDesc(ConsumableOutbound::getCreateTime);
        return Result.suc(outboundService.list(wrapper));
    }

    @PostMapping("/outbound/listPage")
    public Result outboundListPage(@RequestBody QueryPageParam query) {
        Page<ConsumableOutbound> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<ConsumableOutbound> wrapper = new LambdaQueryWrapper<>();

        if (query.getParam() != null) {
            String outboundNo = getString(query.getParam(), "outboundNo");
            String applicantName = getString(query.getParam(), "applicantName");
            String status = getString(query.getParam(), "status");

            if (StringUtils.isNotBlank(outboundNo)) wrapper.like(ConsumableOutbound::getOutboundNo, outboundNo);
            if (StringUtils.isNotBlank(applicantName)) wrapper.like(ConsumableOutbound::getApplicantName, applicantName);
            if (StringUtils.isNotBlank(status)) wrapper.eq(ConsumableOutbound::getStatus, status);
        }

        wrapper.orderByDesc(ConsumableOutbound::getCreateTime);
        IPage<ConsumableOutbound> result = outboundService.page(page, wrapper);
        return Result.suc(result.getRecords(), result.getTotal());
    }

    @GetMapping("/outbound/detail/{id}")
    public Result outboundDetail(@PathVariable Integer id) {
        ConsumableOutbound record = outboundService.getById(id);
        if (record == null) return Result.fail("记录不存在");
        return Result.suc(record);
    }

    // ==================== 审批 ====================

    @PostMapping("/approval/listPage")
    public Result approvalListPage(@RequestBody QueryPageParam query) {
        Page<ConsumableOutbound> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<ConsumableOutbound> wrapper = new LambdaQueryWrapper<>();

        if (query.getParam() != null) {
            String status = getString(query.getParam(), "status");
            if (StringUtils.isNotBlank(status)) {
                wrapper.eq(ConsumableOutbound::getStatus, status);
            }
        }

        wrapper.orderByDesc(ConsumableOutbound::getCreateTime);
        IPage<ConsumableOutbound> result = outboundService.page(page, wrapper);
        return Result.suc(result.getRecords(), result.getTotal());
    }

    @PostMapping("/approval/approve")
    public Result approvalApprove(@RequestBody Map<String, Object> params) {
        Integer id = (Integer) params.get("id");
        String status = (String) params.get("status");
        String approverName = (String) params.get("approverName");
        String remark = (String) params.get("remark");

        ConsumableOutbound record = outboundService.getById(id);
        if (record == null) return Result.fail("记录不存在");
        if (!"pending_approval".equals(record.getStatus())) return Result.fail("当前状态不允许审批");

        record.setStatus(status);
        record.setApproverName(approverName);
        record.setApprovalRemark(remark);
        record.setUpdateTime(LocalDateTime.now());
        outboundService.updateById(record);

        return Result.suc();
    }

    @PostMapping("/approval/fulfill")
    @Transactional
    public Result approvalFulfill(@RequestBody Map<String, Object> params) {
        Integer id = (Integer) params.get("id");

        ConsumableOutbound record = outboundService.getById(id);
        if (record == null) return Result.fail("记录不存在");
        if (!"approved".equals(record.getStatus())) return Result.fail("当前状态不允许出库");

        // parse items JSON and deduct stock
        String itemsJson = record.getItems();
        if (itemsJson == null || itemsJson.trim().isEmpty()) {
            return Result.fail("领用明细为空");
        }

        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            List<Map<String, Object>> items = mapper.readValue(itemsJson, List.class);

            for (Map<String, Object> item : items) {
                Integer consumableId = (Integer) item.get("consumableId");
                Integer quantity = (Integer) item.get("quantity");

                Consumable c = consumableService.getById(consumableId);
                if (c == null) {
                    return Result.fail("耗材ID=" + consumableId + "不存在");
                }
                if (c.getCurrentStock() < quantity) {
                    return Result.fail(c.getName() + "库存不足（当前:" + c.getCurrentStock() + "，需要:" + quantity + "）");
                }
                c.setCurrentStock(c.getCurrentStock() - quantity);
                c.setUpdateTime(LocalDateTime.now());
                consumableService.updateById(c);
            }
        } catch (Exception e) {
            return Result.fail("解析领用明细失败：" + e.getMessage());
        }

        record.setStatus("fulfilled");
        record.setUpdateTime(LocalDateTime.now());
        outboundService.updateById(record);

        return Result.suc();
    }

    private String getString(Map<String, Object> param, String key) {
        Object val = param.get(key);
        return val != null ? val.toString() : null;
    }
}
