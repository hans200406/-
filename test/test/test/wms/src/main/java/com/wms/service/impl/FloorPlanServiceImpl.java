package com.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.FloorPlan;
import com.wms.mapper.FloorPlanMapper;
import com.wms.service.FloorPlanService;
import org.springframework.stereotype.Service;

@Service
public class FloorPlanServiceImpl extends ServiceImpl<FloorPlanMapper, FloorPlan> implements FloorPlanService {
}
