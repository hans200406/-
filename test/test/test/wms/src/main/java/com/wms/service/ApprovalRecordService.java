
package com.wms.service;

import com.wms.entity.ApprovalRecord;

import java.util.List;

public interface ApprovalRecordService {

    ApprovalRecord save(ApprovalRecord record);

    List<ApprovalRecord> getByReservationId(Long reservationId);
}
