package com.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.Campus;
import com.wms.mapper.CampusMapper;
import com.wms.service.CampusService;
import org.springframework.stereotype.Service;

@Service
public class CampusServiceImpl extends ServiceImpl<CampusMapper, Campus> implements CampusService {
}
