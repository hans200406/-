package com.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.ConsumableInbound;
import com.wms.mapper.ConsumableInboundMapper;
import com.wms.service.ConsumableInboundService;
import org.springframework.stereotype.Service;

@Service
public class ConsumableInboundServiceImpl extends ServiceImpl<ConsumableInboundMapper, ConsumableInbound> implements ConsumableInboundService {
}
