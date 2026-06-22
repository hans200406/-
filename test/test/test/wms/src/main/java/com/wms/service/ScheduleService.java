package com.wms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wms.entity.Schedule;

import java.util.List;
import java.util.Map;

public interface ScheduleService {

    IPage<Schedule> search(Map<String, Object> params);

    Schedule getById(Long id);

    Schedule add(Schedule schedule);

    Schedule update(Schedule schedule);

    boolean delete(Long id);

    List<Map<String, Object>> getTasks(Map<String, Object> params);

    List<Map<String, Object>> getAvailableLabs(Map<String, Object> params);

    Map<String, Object> checkConflict(Map<String, Object> params);

    boolean batchAdd(Map<String, Object> params);
}