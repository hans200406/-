package com.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.EquipmentBorrowItem;
import com.wms.mapper.EquipmentBorrowItemMapper;
import com.wms.service.EquipmentBorrowItemService;
import org.springframework.stereotype.Service;

@Service
public class EquipmentBorrowItemServiceImpl extends ServiceImpl<EquipmentBorrowItemMapper, EquipmentBorrowItem> implements EquipmentBorrowItemService {
}
