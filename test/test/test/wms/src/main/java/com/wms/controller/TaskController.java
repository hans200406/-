package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.Result;
import com.wms.entity.ExperimentTask;
import com.wms.mapper.ExperimentTaskMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/task")
public class TaskController {

    @Autowired
    private ExperimentTaskMapper taskMapper;

    // ==================== PC端教学任务接口 ====================

    /**
     * 教学任务列表（PC端）
     */
    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(required = false) Long teacherId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) String course,
            @RequestParam(required = false) String classField,
            @RequestParam(required = false) String teacher,
            @RequestParam(required = false) String status) {

        Map<String, Object> result = new HashMap<>();
        try {
            var wrapper = Wrappers.<ExperimentTask>lambdaQuery();

            if (teacherId != null) wrapper.eq(ExperimentTask::getTeacherId, teacherId);
            if (code != null && !code.isEmpty() && !"null".equals(code)) {
                wrapper.like(ExperimentTask::getCourseCategory, code);
            }
            if (status != null && !status.isEmpty() && !"null".equals(status)) {
                wrapper.eq(ExperimentTask::getStatus, Integer.valueOf(status));
            }

            Page<ExperimentTask> page = new Page<>(pageNum, pageSize);
            IPage<ExperimentTask> pageResult = taskMapper.selectPage(page, wrapper);

            result.put("code", 200);
            result.put("msg", "success");
            result.put("data", pageResult.getRecords());
            result.put("total", pageResult.getTotal());
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "查询失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 新增教学任务（PC端）
     */
    @PostMapping("/add")
    public Result add(@RequestBody ExperimentTask task) {
        try {
            boolean ok = taskMapper.insert(task) > 0;
            return ok ? Result.suc() : Result.fail("新增失败");
        } catch (Exception e) {
            return Result.fail("新增失败: " + e.getMessage());
        }
    }

    /**
     * 更新教学任务（PC端）
     */
    @PostMapping("/update")
    public Result update(@RequestBody ExperimentTask task) {
        try {
            boolean ok = taskMapper.updateById(task) > 0;
            return ok ? Result.suc() : Result.fail("更新失败");
        } catch (Exception e) {
            return Result.fail("更新失败: " + e.getMessage());
        }
    }

    /**
     * 删除教学任务（PC端）
     */
    @PostMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        try {
            boolean ok = taskMapper.deleteById(id) > 0;
            return ok ? Result.suc() : Result.fail("删除失败");
        } catch (Exception e) {
            return Result.fail("删除失败: " + e.getMessage());
        }
    }

    /**
     * 修改教学任务状态（PC端）
     */
    @PostMapping("/status/{id}")
    public Result updateStatus(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        try {
            ExperimentTask task = taskMapper.selectById(id);
            if (task == null) return Result.fail("任务不存在");
            if (body.get("status") != null) {
                task.setStatus(Integer.valueOf(body.get("status").toString()));
            }
            boolean ok = taskMapper.updateById(task) > 0;
            return ok ? Result.suc() : Result.fail("状态更新失败");
        } catch (Exception e) {
            return Result.fail("状态更新失败: " + e.getMessage());
        }
    }

    // ==================== 小程序接口 ====================

    /**
     * 获取成绩列表（小程序用）
     */
    @GetMapping("/scores")
    public Map<String, Object> getScores(
            @RequestParam Long taskId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "100") Integer pageSize) {

        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> scores = new ArrayList<>();
        result.put("code", 0);
        result.put("msg", "success");
        result.put("data", Map.of("records", scores, "total", 0));
        return result;
    }

    /**
     * 保存成绩（小程序用）
     */
    @PostMapping("/saveScore")
    public Map<String, Object> saveScore(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 0);
        result.put("msg", "保存成功");
        return result;
    }
}
