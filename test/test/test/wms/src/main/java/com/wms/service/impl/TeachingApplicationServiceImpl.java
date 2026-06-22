package com.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.TeachingApplication;
import com.wms.mapper.TeachingApplicationMapper;
import com.wms.service.TeachingApplicationService;
import org.springframework.stereotype.Service;

@Service
public class TeachingApplicationServiceImpl extends ServiceImpl<TeachingApplicationMapper, TeachingApplication> implements TeachingApplicationService {
}
