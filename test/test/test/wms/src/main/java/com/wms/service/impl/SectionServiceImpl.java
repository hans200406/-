package com.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.Section;
import com.wms.mapper.SectionMapper;
import com.wms.service.SectionService;
import org.springframework.stereotype.Service;

@Service
public class SectionServiceImpl extends ServiceImpl<SectionMapper, Section> implements SectionService {
}