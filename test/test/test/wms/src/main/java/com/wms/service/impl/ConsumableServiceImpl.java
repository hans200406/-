package com.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.Consumable;
import com.wms.mapper.ConsumableMapper;
import com.wms.service.ConsumableService;
import org.springframework.stereotype.Service;

@Service
public class ConsumableServiceImpl extends ServiceImpl<ConsumableMapper, Consumable> implements ConsumableService {
}
