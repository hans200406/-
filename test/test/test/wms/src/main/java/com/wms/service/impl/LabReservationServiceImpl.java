package com.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.LabReservation;
import com.wms.mapper.LabReservationMapper;
import com.wms.service.LabReservationService;
import org.springframework.stereotype.Service;

@Service
public class LabReservationServiceImpl extends ServiceImpl<LabReservationMapper, LabReservation> implements LabReservationService {
}
