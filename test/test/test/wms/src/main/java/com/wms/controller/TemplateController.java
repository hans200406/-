package com.wms.controller;

import com.wms.entity.ExportTemplate;
import com.wms.service.ExportTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/template")
public class TemplateController {

    @Autowired
    private ExportTemplateService exportTemplateService;

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ExportTemplate> templates = exportTemplateService.getAllTemplates();
            result.put("code", 0);
            result.put("data", templates);
            result.put("msg", "查询成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "查询失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/get/{id}")
    public Map<String, Object> getById(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            ExportTemplate template = exportTemplateService.getTemplateById(id);
            result.put("code", 0);
            result.put("data", template);
            result.put("msg", "查询成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "查询失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody ExportTemplate template) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = exportTemplateService.addTemplate(template);
            if (success) {
                result.put("code", 0);
                result.put("msg", "新增成功");
            } else {
                result.put("code", 500);
                result.put("msg", "新增失败");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "新增失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody ExportTemplate template) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = exportTemplateService.updateTemplate(template);
            if (success) {
                result.put("code", 0);
                result.put("msg", "更新成功");
            } else {
                result.put("code", 500);
                result.put("msg", "更新失败");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "更新失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = exportTemplateService.deleteTemplate(id);
            if (success) {
                result.put("code", 0);
                result.put("msg", "删除成功");
            } else {
                result.put("code", 500);
                result.put("msg", "删除失败");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "删除失败: " + e.getMessage());
        }
        return result;
    }
}
