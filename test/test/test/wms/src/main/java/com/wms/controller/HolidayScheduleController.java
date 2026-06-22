package com.wms.controller;

import com.wms.common.Result;
import com.wms.entity.HolidaySchedule;
import com.wms.service.HolidayScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/holiday")
public class HolidayScheduleController {

    @Autowired
    private HolidayScheduleService holidayScheduleService;

    // 获取所有节假日
    @GetMapping("/list")
    public Result list() {
        List<HolidaySchedule> list = holidayScheduleService.list();
        return Result.suc(list);
    }

    // 新增节假日
    @PostMapping("/add")
    public Result add(@RequestBody HolidaySchedule holidaySchedule) {
        return holidayScheduleService.save(holidaySchedule) ? Result.suc() : Result.fail();
    }

    // 编辑节假日
    @PostMapping("/update")
    public Result update(@RequestBody HolidaySchedule holidaySchedule) {
        return holidayScheduleService.updateById(holidaySchedule) ? Result.suc() : Result.fail();
    }

    // 删除节假日
    @PostMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        return holidayScheduleService.removeById(id) ? Result.suc() : Result.fail();
    }
}
