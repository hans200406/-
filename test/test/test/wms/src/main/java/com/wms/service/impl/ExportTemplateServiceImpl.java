package com.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.ExportTemplate;
import com.wms.mapper.ExportTemplateMapper;
import com.wms.service.ExportTemplateService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExportTemplateServiceImpl extends ServiceImpl<ExportTemplateMapper, ExportTemplate> implements ExportTemplateService {

    @Override
    public List<ExportTemplate> getAllTemplates() {
        return list();
    }

    @Override
    public ExportTemplate getTemplateById(Integer id) {
        return getById(id);
    }

    @Override
    public boolean addTemplate(ExportTemplate template) {
        return save(template);
    }

    @Override
    public boolean updateTemplate(ExportTemplate template) {
        return updateById(template);
    }

    @Override
    public boolean deleteTemplate(Integer id) {
        return removeById(id);
    }
}
