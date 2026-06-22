package com.wms.controller;

import com.wms.common.Result;
import com.wms.entity.Semester;
import com.wms.service.SemesterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/semester")
public class SemesterController {

    @Autowired
    private SemesterService semesterService;

    @GetMapping("/list")
    public Result list(@RequestParam(value = "semesterCode", required = false) String semesterCode, 
                      @RequestParam(value = "semesterName", required = false) String semesterName, 
                      @RequestParam(value = "academicYear", required = false) String academicYear,
                      @RequestParam(value = "status", required = false) String status,
                      @RequestParam(value = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                      @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        List<Semester> list = semesterService.list();
        // 简单的前端过滤，实际项目中应该在数据库层面进行查询
        if (semesterCode != null && !semesterCode.isEmpty()) {
            list = list.stream().filter(semester -> semester.getSemesterCode().contains(semesterCode)).collect(java.util.stream.Collectors.toList());
        }
        if (semesterName != null && !semesterName.isEmpty()) {
            list = list.stream().filter(semester -> semester.getSemesterName().contains(semesterName)).collect(java.util.stream.Collectors.toList());
        }
        if (academicYear != null && !academicYear.isEmpty()) {
            list = list.stream().filter(semester -> semester.getAcademicYear().contains(academicYear)).collect(java.util.stream.Collectors.toList());
        }
        if (status != null && !status.isEmpty()) {
            if ("正常".equals(status)) {
                list = list.stream().filter(semester -> "Y".equals(semester.getStatus())).collect(java.util.stream.Collectors.toList());
            } else if ("禁用".equals(status)) {
                list = list.stream().filter(semester -> "N".equals(semester.getStatus())).collect(java.util.stream.Collectors.toList());
            } else if ("Y".equals(status) || "N".equals(status)) {
                list = list.stream().filter(semester -> status.equals(semester.getStatus())).collect(java.util.stream.Collectors.toList());
            }
        }
        
        // 简单的分页处理，实际项目中应该在数据库层面进行分页
        int total = list.size();
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        if (start < total) {
            list = list.subList(start, end);
        } else {
            list = new java.util.ArrayList<>();
        }
        
        // 构建分页响应
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("data", list);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        
        return Result.suc(result);
    }

    @PostMapping("/save")
    public Result save(@RequestBody Semester semester) {
        // 如果设置为当前学期，先将所有其他学期的currentSemester设置为N
        if ("Y".equals(semester.getCurrentSemester())) {
            List<Semester> allSemesters = semesterService.list();
            for (Semester s : allSemesters) {
                s.setCurrentSemester("N");
                semesterService.updateById(s);
            }
        }
        return semesterService.save(semester) ? Result.suc() : Result.fail();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Semester semester) {
        // 如果设置为当前学期，先将所有其他学期的currentSemester设置为N
        if ("Y".equals(semester.getCurrentSemester())) {
            List<Semester> allSemesters = semesterService.list();
            for (Semester s : allSemesters) {
                if (!s.getId().equals(semester.getId())) {
                    s.setCurrentSemester("N");
                    semesterService.updateById(s);
                }
            }
        }
        return semesterService.updateById(semester) ? Result.suc() : Result.fail();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        return semesterService.removeById(id) ? Result.suc() : Result.fail();
    }

    @PutMapping("/status/{id}")
    public Result status(@PathVariable Integer id) {
        Semester semester = semesterService.getById(id);
        if (semester != null) {
            semester.setStatus("Y".equals(semester.getStatus()) ? "N" : "Y");
            return semesterService.updateById(semester) ? Result.suc() : Result.fail();
        }
        return Result.fail();
    }

    @PutMapping("/setCurrent/{id}")
    public Result setCurrent(@PathVariable Integer id) {
        // 先将所有其他学期的currentSemester设置为N
        List<Semester> allSemesters = semesterService.list();
        for (Semester s : allSemesters) {
            s.setCurrentSemester("N");
            semesterService.updateById(s);
        }
        // 将指定学期设置为当前学期
        Semester semester = semesterService.getById(id);
        if (semester != null) {
            semester.setCurrentSemester("Y");
            return semesterService.updateById(semester) ? Result.suc() : Result.fail();
        }
        return Result.fail();
    }

    @GetMapping("/current")
    public Result getCurrentSemester() {
        List<Semester> allSemesters = semesterService.list();
        for (Semester semester : allSemesters) {
            if ("Y".equals(semester.getCurrentSemester())) {
                return Result.suc(semester);
            }
        }
        // 如果没有设置当前学期，返回第一个学期
        if (!allSemesters.isEmpty()) {
            return Result.suc(allSemesters.get(0));
        }
        return Result.fail();
    }
}