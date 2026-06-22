package com.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.EquipmentBorrowRecord;
import com.wms.mapper.EquipmentBorrowRecordMapper;
import com.wms.service.EquipmentBorrowRecordService;
import org.springframework.stereotype.Service;

@Service
public class EquipmentBorrowRecordServiceImpl extends ServiceImpl<EquipmentBorrowRecordMapper, EquipmentBorrowRecord> implements EquipmentBorrowRecordService {
}
