package com.wms.controller;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/checkin")
public class CheckinController {

    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam Long scheduleId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "100") Integer pageSize) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            // 模拟数据
            List<Map<String, Object>> checkins = new ArrayList<>();
            
            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", Map.of(
                    "records", checkins,
                    "total", checkins.size()
            ));
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取签到列表失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/manual")
    public Map<String, Object> manualCheckin(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long scheduleId = params.get("scheduleId") != null ? Long.parseLong(params.get("scheduleId").toString()) : null;
            Long studentId = params.get("studentId") != null ? Long.parseLong(params.get("studentId").toString()) : null;
            Long operatorId = params.get("operatorId") != null ? Long.parseLong(params.get("operatorId").toString()) : null;
            
            // 这里可以实现手动签到逻辑
            
            result.put("code", 0);
            result.put("msg", "签到成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "签到失败: " + e.getMessage());
        }
        return result;
    }
}