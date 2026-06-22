package com.wms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wms.entity.EquipmentVerification;

public interface EquipmentVerificationService extends IService<EquipmentVerification> {
    EquipmentVerification findByAssetNo(String assetNo);
}