package com.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.HolidaySchedule;
import com.wms.mapper.HolidayScheduleMapper;
import com.wms.service.HolidayScheduleService;
import org.springframework.stereotype.Service;

@Service
public class HolidayScheduleServiceImpl extends ServiceImpl<HolidayScheduleMapper, HolidaySchedule> implements HolidayScheduleService {
}
