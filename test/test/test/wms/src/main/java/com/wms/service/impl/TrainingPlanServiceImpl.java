package com.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.TrainingPlan;
import com.wms.mapper.TrainingPlanMapper;
import com.wms.service.TrainingPlanService;
import org.springframework.stereotype.Service;

@Service
public class TrainingPlanServiceImpl extends ServiceImpl<TrainingPlanMapper, TrainingPlan> implements TrainingPlanService {
}
