
package com.wms.service.impl;

import com.wms.entity.ApprovalRecord;
import com.wms.mapper.ApprovalRecordMapper;
import com.wms.service.ApprovalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApprovalRecordServiceImpl implements ApprovalRecordService {

    @Autowired
    private ApprovalRecordMapper approvalRecordMapper;

    @Override
    public ApprovalRecord save(ApprovalRecord record) {
        approvalRecordMapper.insert(record);
        return record;
    }

    @Override
    public List<ApprovalRecord> getByReservationId(Long reservationId) {
        return approvalRecordMapper.selectByReservationId(reservationId);
    }
}
