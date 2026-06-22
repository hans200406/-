package com.wms.controller;

import com.wms.service.OperationLogService;
import com.wms.entity.OperationLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/operationLog")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    @PostMapping("/listPage")
    public Map<String, Object> listPage(@RequestBody Map<String, Object> params) {
        // 获取分页参数
        int pageNum = params.containsKey("pageNum") ? (int) params.get("pageNum") : 1;
        int pageSize = params.containsKey("pageSize") ? (int) params.get("pageSize") : 10;

        // 获取筛选参数
        Map<String, Object> param = params.containsKey("param") ? (Map<String, Object>) params.get("param") : null;
        String userNo = param != null && param.containsKey("userNo") ? (String) param.get("userNo") : null;
        String module = param != null && param.containsKey("module") ? (String) param.get("module") : null;
        String startTime = param != null && param.containsKey("startTime") ? (String) param.get("startTime") : null;
        String endTime = param != null && param.containsKey("endTime") ? (String) param.get("endTime") : null;

        // 获取排序参数
        String sortField = params.containsKey("sortField") ? (String) params.get("sortField") : null;
        String sortOrder = params.containsKey("sortOrder") ? (String) params.get("sortOrder") : null;

        // 查询所有数据
        List<OperationLog> list = operationLogService.list();

        // 应用筛选条件
        if (userNo != null && !userNo.isEmpty()) {
            final String searchUserNo = userNo;
            list = list.stream()
                .filter(log -> log.getUserNo() != null && log.getUserNo().contains(searchUserNo))
                .collect(Collectors.toList());
        }
        if (module != null && !module.isEmpty()) {
            final String searchModule = module;
            list = list.stream()
                .filter(log -> log.getModule() != null && log.getModule().equals(searchModule))
                .collect(Collectors.toList());
        }
        if (startTime != null && !startTime.isEmpty()) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            try {
                final Date start = sdf.parse(startTime);
                list = list.stream()
                    .filter(log -> log.getOperateTime() != null && !log.getOperateTime().before(start))
                    .collect(Collectors.toList());
            } catch (Exception e) {
            }
        }
        if (endTime != null && !endTime.isEmpty()) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            try {
                final Date end = sdf.parse(endTime);
                list = list.stream()
                    .filter(log -> log.getOperateTime() != null && !log.getOperateTime().after(end))
                    .collect(Collectors.toList());
            } catch (Exception e) {
            }
        }

        // 记录总数（筛选后）
        int total = list.size();

        // 处理排序
        if (sortField != null && sortOrder != null && !sortField.isEmpty() && !sortOrder.isEmpty()) {
            if ("id".equals(sortField)) {
                if ("ascending".equals(sortOrder)) {
                    list.sort((a, b) -> a.getId().compareTo(b.getId()));
                } else {
                    list.sort((a, b) -> b.getId().compareTo(a.getId()));
                }
            }
        } else {
            // 默认按ID升序排序
            list.sort((a, b) -> a.getId().compareTo(b.getId()));
        }

        // 计算分页范围
        int fromIndex = (pageNum - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, list.size());
        if (fromIndex >= list.size()) {
            list = new java.util.ArrayList<>();
        } else {
            list = list.subList(fromIndex, toIndex);
        }

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("code", 200);
        result.put("value", list);
        result.put("total", total);
        return result;
    }

    @GetMapping("/moduleList")
    public Map<String, Object> moduleList() {
        List<OperationLog> list = operationLogService.list();
        List<String> modules = list.stream()
            .map(OperationLog::getModule)
            .distinct()
            .collect(Collectors.toList());
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("code", 200);
        result.put("value", modules);
        return result;
    }

    @PostMapping("/clear")
    public Map<String, Object> clear() {
        operationLogService.remove(null);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("code", 200);
        return result;
    }

    @GetMapping("/del")
    public Map<String, Object> del(@RequestParam Integer id) {
        operationLogService.removeById(id);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("code", 200);
        return result;
    }
}