package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.Result;
import com.wms.entity.Course;
import com.wms.entity.Schedule;
import com.wms.mapper.CourseMapper;
import com.wms.mapper.ScheduleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/course")
public class CourseController {

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private ScheduleMapper scheduleMapper;

    // ==================== PC端课程管理接口（基于Course实体） ====================

    /**
     * 课程列表查询（PC端）
     */
    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(required = false) String courseCode,
            @RequestParam(required = false) String courseName,
            @RequestParam(required = false) String nature,
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Map<String, Object> result = new HashMap<>();
        try {
            var wrapper = Wrappers.<Course>lambdaQuery();
            if (courseCode != null && !courseCode.isEmpty()) {
                wrapper.like(Course::getCourseCode, courseCode);
            }
            if (courseName != null && !courseName.isEmpty() && !"null".equals(courseName)) {
                wrapper.like(Course::getCourseName, courseName);
            }
            if (nature != null && !nature.isEmpty() && !"null".equals(nature)) {
                wrapper.like(Course::getNature, nature);
            }
            if (semester != null && !semester.isEmpty() && !"null".equals(semester)) {
                wrapper.like(Course::getSemester, semester);
            }
            if (status != null && !status.isEmpty() && !"null".equals(status)) {
                wrapper.eq(Course::getStatus, status);
            }

            Page<Course> page = new Page<>(pageNum, pageSize);
            IPage<Course> pageResult = courseMapper.selectPage(page, wrapper);

            // 返回嵌套格式，与SemesterController一致，前端通过 res.data.data.data 获取
            Map<String, Object> dataMap = new HashMap<>();
            dataMap.put("data", pageResult.getRecords());
            dataMap.put("total", pageResult.getTotal());

            result.put("code", 200);
            result.put("msg", "success");
            result.put("data", dataMap);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "查询失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 新增课程（PC端）
     */
    @PostMapping("/save")
    public Result save(@RequestBody Course course) {
        try {
            if (course.getStatus() == null) course.setStatus("Y");
            boolean ok = courseMapper.insert(course) > 0;
            return ok ? Result.suc() : Result.fail("新增失败");
        } catch (Exception e) {
            return Result.fail("新增失败: " + e.getMessage());
        }
    }

    /**
     * 更新课程（PC端）
     */
    @PutMapping("/update")
    public Result update(@RequestBody Course course) {
        try {
            boolean ok = courseMapper.updateById(course) > 0;
            return ok ? Result.suc() : Result.fail("更新失败");
        } catch (Exception e) {
            return Result.fail("更新失败: " + e.getMessage());
        }
    }

    /**
     * 删除课程（PC端）
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        try {
            boolean ok = courseMapper.deleteById(id) > 0;
            return ok ? Result.suc() : Result.fail("删除失败");
        } catch (Exception e) {
            return Result.fail("删除失败: " + e.getMessage());
        }
    }

    /**
     * 修改课程状态（PC端）
     */
    @PutMapping("/status/{id}")
    public Result updateStatus(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        try {
            Course course = courseMapper.selectById(id);
            if (course == null) return Result.fail("课程不存在");
            if (body.containsKey("status")) {
                course.setStatus(body.get("status"));
            }
            boolean ok = courseMapper.updateById(course) > 0;
            return ok ? Result.suc() : Result.fail("状态更新失败");
        } catch (Exception e) {
            return Result.fail("状态更新失败: " + e.getMessage());
        }
    }

    // ==================== 小程序接口（基于Schedule实体） ====================

    @GetMapping("/students")
    public Map<String, Object> getCourseStudents(
            @RequestParam Long scheduleId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "100") Integer pageSize) {

        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> students = new ArrayList<>();
        result.put("code", 0);
        result.put("msg", "success");
        result.put("data", Map.of("records", students, "total", 0));
        return result;
    }

    @PostMapping("/addStudent")
    public Map<String, Object> addStudent(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 0);
        result.put("msg", "添加成功");
        return result;
    }

    @PostMapping("/removeStudent")
    public Map<String, Object> removeStudent(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 0);
        result.put("msg", "移除成功");
        return result;
    }
}
