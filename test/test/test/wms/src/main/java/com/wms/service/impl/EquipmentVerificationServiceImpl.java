package com.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.EquipmentVerification;
import com.wms.mapper.EquipmentVerificationMapper;
import com.wms.service.EquipmentVerificationService;
import org.springframework.stereotype.Service;

@Service
public class EquipmentVerificationServiceImpl extends ServiceImpl<EquipmentVerificationMapper, EquipmentVerification> implements EquipmentVerificationService {

    @Override
    public EquipmentVerification findByAssetNo(String assetNo) {
        return getById(assetNo);
    }
}