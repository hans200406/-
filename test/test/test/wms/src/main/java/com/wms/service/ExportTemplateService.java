package com.wms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wms.entity.ExportTemplate;

import java.util.List;

public interface ExportTemplateService extends IService<ExportTemplate> {

    List<ExportTemplate> getAllTemplates();

    ExportTemplate getTemplateById(Integer id);

    boolean addTemplate(ExportTemplate template);

    boolean updateTemplate(ExportTemplate template);

    boolean deleteTemplate(Integer id);
}
