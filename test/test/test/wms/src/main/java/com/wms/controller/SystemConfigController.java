package com.wms.controller;

import com.wms.common.Result;
import com.wms.entity.SystemConfig;
import com.wms.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/config")
public class SystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    @GetMapping("/list")
    public Result list(@RequestParam(value = "configKey", required = false) String configKey, 
                      @RequestParam(value = "configName", required = false) String configName, 
                      @RequestParam(value = "configGroup", required = false) String configGroup,
                      @RequestParam(value = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                      @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        List<SystemConfig> list = systemConfigService.list();
        // 简单的前端过滤，实际项目中应该在数据库层面进行查询
        if (configKey != null && !configKey.isEmpty()) {
            list = list.stream().filter(config -> config.getConfigKey().contains(configKey)).collect(java.util.stream.Collectors.toList());
        }
        if (configName != null && !configName.isEmpty()) {
            list = list.stream().filter(config -> config.getConfigName().contains(configName)).collect(java.util.stream.Collectors.toList());
        }
        if (configGroup != null && !configGroup.isEmpty()) {
            list = list.stream().filter(config -> config.getConfigGroup().contains(configGroup)).collect(java.util.stream.Collectors.toList());
        }
        
        // 简单的分页处理，实际项目中应该在数据库层面进行分页
        int total = list.size();
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        if (start < total) {
            list = list.subList(start, end);
        } else {
            list = new java.util.ArrayList<>();
        }
        
        // 构建分页响应
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("data", list);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        
        return Result.suc(result);
    }

    @PostMapping("/save")
    public Result save(@RequestBody SystemConfig systemConfig) {
        return systemConfigService.save(systemConfig) ? Result.suc() : Result.fail();
    }

    @PutMapping("/update")
    public Result update(@RequestBody SystemConfig systemConfig) {
        return systemConfigService.updateById(systemConfig) ? Result.suc() : Result.fail();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        return systemConfigService.removeById(id) ? Result.suc() : Result.fail();
    }
}