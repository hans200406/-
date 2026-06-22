package com.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.EquipmentManagement;
import com.wms.mapper.EquipmentManagementMapper;
import com.wms.service.EquipmentManagementService;
import org.springframework.stereotype.Service;

@Service
public class EquipmentManagementServiceImpl extends ServiceImpl<EquipmentManagementMapper, EquipmentManagement> implements EquipmentManagementService {
}