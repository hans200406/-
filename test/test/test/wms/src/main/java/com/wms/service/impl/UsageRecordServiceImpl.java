package com.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.UsageRecord;
import com.wms.mapper.UsageRecordMapper;
import com.wms.service.UsageRecordService;
import org.springframework.stereotype.Service;

@Service
public class UsageRecordServiceImpl extends ServiceImpl<UsageRecordMapper, UsageRecord> implements UsageRecordService {
}
