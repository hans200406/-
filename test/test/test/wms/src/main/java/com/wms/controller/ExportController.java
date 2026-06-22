package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.wms.entity.*;
import com.wms.service.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.xwpf.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/export")
public class ExportController {

    private static final Logger logger = LoggerFactory.getLogger(ExportController.class);

    @Autowired
    private ExperimentTaskService experimentTaskService;
    @Autowired
    private ExperimentProjectService experimentProjectService;
    @Autowired
    private TrainingPlanService trainingPlanService;
    @Autowired
    private SemesterService semesterService;
    @Autowired
    private CourseService courseService;
    @Autowired
    private OrganizationService organizationService;
    @Autowired
    private ExportTemplateService exportTemplateService;
    
    private ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/experimentTask")
    public void exportExperimentTask(@RequestParam(required = false) Integer semesterId,
                                     @RequestParam(required = false) Integer templateId,
                                     HttpServletResponse response) throws IOException {
        logger.info("开始导出实验课程教学任务一览表, semesterId: {}, templateId: {}", semesterId, templateId);

        List<Map<String, Object>> dataList = loadExperimentTaskData(semesterId);
        List<TemplateField> fields = getTemplateFields(templateId, "experimentTask");
        
        String semesterInfo = "2024 — 2025 学年第 1 学期";
        if (semesterId != null) {
            Semester semester = semesterService.getById(semesterId);
            if (semester != null) {
                semesterInfo = semester.getSemesterName();
            }
        }

        XWPFDocument document = createWordDocument("实验课程教学任务一览表", semesterInfo, fields, dataList);
        outputDocument(document, "实验课程教学任务一览表", response);
        logger.info("导出实验课程教学任务一览表完成");
    }

    @GetMapping("/projectLibrary")
    public void exportProjectLibrary(@RequestParam(required = false) Integer semesterId,
                                     @RequestParam(required = false) Integer templateId,
                                     HttpServletResponse response) throws IOException {
        logger.info("开始导出实验项目库, semesterId: {}, templateId: {}", semesterId, templateId);

        List<Map<String, Object>> dataList = loadProjectData(semesterId);
        List<TemplateField> fields = getTemplateFields(templateId, "projectLibrary");

        XWPFDocument document = createWordDocument("实验项目库", "2024 — 2025 学年第 1 学期", fields, dataList);
        outputDocument(document, "实验项目库", response);
        logger.info("导出实验项目库完成");
    }

    @GetMapping("/trainingPlan")
    public void exportTrainingPlan(@RequestParam(required = false) Integer semesterId,
                                   @RequestParam(required = false) Integer templateId,
                                   HttpServletResponse response) throws IOException {
        logger.info("开始导出实训教学计划表, semesterId: {}, templateId: {}", semesterId, templateId);

        List<Map<String, Object>> dataList = loadTrainingPlanData(semesterId);
        List<TemplateField> fields = getTemplateFields(templateId, "trainingPlan");

        XWPFDocument document = createWordDocument("实训教学计划表", "2024 — 2025 学年第 1 学期", fields, dataList);
        outputDocument(document, "实训教学计划表", response);
        logger.info("导出实训教学计划表完成");
    }

    private List<TemplateField> getTemplateFields(Integer templateId, String dataSource) {
        if (templateId != null) {
            ExportTemplate template = exportTemplateService.getTemplateById(templateId);
            if (template != null && template.getFieldsJson() != null) {
                try {
                    return objectMapper.readValue(template.getFieldsJson(), 
                        new TypeReference<List<TemplateField>>() {});
                } catch (Exception e) {
                    logger.error("解析模板字段失败", e);
                }
            }
        }
        return getDefaultFields(dataSource);
    }

    private List<TemplateField> getDefaultFields(String dataSource) {
        List<TemplateField> fields = new ArrayList<>();
        switch (dataSource) {
            case "experimentTask":
                fields.add(new TemplateField("专业、班级", "className", 1500));
                fields.add(new TemplateField("学生人数", "studentCount", 1000));
                fields.add(new TemplateField("实验课程名称", "courseName", 2000));
                fields.add(new TemplateField("实验总学时", "totalExpHours", 1000));
                fields.add(new TemplateField("本学期实验学时", "semesterExpHours", 1500));
                fields.add(new TemplateField("课程承担部门", "organizationName", 1500));
                fields.add(new TemplateField("实验指导教师姓名及职称", "teacherInfo", 2500));
                break;
            case "projectLibrary":
                fields.add(new TemplateField("项目名称", "projectName", 2000));
                fields.add(new TemplateField("实验学时", "experimentHours", 1000));
                fields.add(new TemplateField("实验类别", "experimentCategory", 1500));
                fields.add(new TemplateField("实验要求", "experimentRequirement", 1500));
                break;
            case "trainingPlan":
                fields.add(new TemplateField("课程名称", "courseName", 2000));
                fields.add(new TemplateField("实训组织方式", "organizationType", 1500));
                fields.add(new TemplateField("实训地点", "location", 2000));
                fields.add(new TemplateField("实训目的", "purposeRequirements", 2500));
                break;
            default:
                fields.add(new TemplateField("名称", "name", 2000));
                fields.add(new TemplateField("描述", "description", 3000));
        }
        return fields;
    }

    private List<Map<String, Object>> loadExperimentTaskData(Integer semesterId) {
        QueryWrapper<ExperimentTask> queryWrapper = new QueryWrapper<>();
        if (semesterId != null) {
            queryWrapper.eq("semester_id", semesterId);
        }
        List<ExperimentTask> tasks = experimentTaskService.list(queryWrapper);
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (ExperimentTask task : tasks) {
            Map<String, Object> data = new HashMap<>();
            data.put("id", task.getId());
            data.put("className", task.getClassName() != null ? task.getClassName() : "");
            data.put("studentCount", task.getStudentCount() != null ? task.getStudentCount() : 0);
            data.put("studentLevel", task.getStudentLevel() != null ? task.getStudentLevel() : "");
            data.put("courseName", getCourseName(task.getCourseId()));
            data.put("totalExpHours", task.getTotalExpHours() != null ? task.getTotalExpHours() : 0);
            data.put("semesterExpHours", task.getSemesterExpHours() != null ? task.getSemesterExpHours() : 0);
            data.put("totalPracticeHours", task.getTotalPracticeHours() != null ? task.getTotalPracticeHours() : 0);
            data.put("semesterPracticeHours", task.getSemesterPracticeHours() != null ? task.getSemesterPracticeHours() : 0);
            data.put("totalTrainingHours", task.getTotalTrainingHours() != null ? task.getTotalTrainingHours() : 0);
            data.put("semesterTrainingHours", task.getSemesterTrainingHours() != null ? task.getSemesterTrainingHours() : 0);
            data.put("organizationName", getOrganizationName(task.getOrganizationId()));
            data.put("departmentName", task.getDepartmentName() != null ? task.getDepartmentName() : "");
            data.put("teacherName", task.getTeacherName() != null ? task.getTeacherName() : "");
            data.put("teacherTitle", task.getTeacherTitle() != null ? task.getTeacherTitle() : "");
            data.put("technicalStaffName", task.getTechnicianName() != null ? task.getTechnicianName() : "");
            data.put("technicalStaffTitle", task.getTechnicianTitle() != null ? task.getTechnicianTitle() : "");
            data.put("textbookName", task.getTextbookName() != null ? task.getTextbookName() : "");
            data.put("guideBookName", task.getGuidebookName() != null ? task.getGuidebookName() : "");
            data.put("teacherInfo", (task.getTeacherName() != null ? task.getTeacherName() : "") + 
                (task.getTeacherTitle() != null ? " (" + task.getTeacherTitle() + ")" : ""));
            result.add(data);
        }
        
        if (result.isEmpty()) {
            result.add(createEmptyData(getDefaultFields("experimentTask")));
        }
        
        return result;
    }

    private List<Map<String, Object>> loadProjectData(Integer semesterId) {
        List<ExperimentProject> projects = experimentProjectService.list();
        List<Map<String, Object>> result = new ArrayList<>();
        for (ExperimentProject project : projects) {
            Map<String, Object> data = new HashMap<>();
            data.put("id", project.getId());
            data.put("projectName", project.getProjectName() != null ? project.getProjectName() : "");
            data.put("experimentHours", project.getExperimentHours() != null ? project.getExperimentHours() : 0);
            data.put("experimentCategory", project.getExperimentCategory() != null ? project.getExperimentCategory() : "");
            data.put("experimentRequirement", project.getExperimentRequirement() != null ? project.getExperimentRequirement() : "");
            result.add(data);
        }
        
        if (result.isEmpty()) {
            result.add(createEmptyData(getDefaultFields("projectLibrary")));
        }
        
        return result;
    }

    private List<Map<String, Object>> loadTrainingPlanData(Integer semesterId) {
        List<TrainingPlan> plans = trainingPlanService.list();
        List<Map<String, Object>> result = new ArrayList<>();
        for (TrainingPlan plan : plans) {
            Map<String, Object> data = new HashMap<>();
            data.put("id", plan.getId());
            data.put("courseName", getCourseName(plan.getCourseId()));
            data.put("organizationType", plan.getOrganizationType() != null ? plan.getOrganizationType() : "");
            data.put("location", plan.getLocation() != null ? plan.getLocation() : "");
            data.put("purposeRequirements", plan.getPurposeRequirements() != null ? plan.getPurposeRequirements() : "");
            data.put("contentSchedule", plan.getContentSchedule() != null ? plan.getContentSchedule() : "");
            data.put("trainingMethod", plan.getTrainingMethod() != null ? plan.getTrainingMethod() : "");
            data.put("assessmentMethod", plan.getAssessmentMethod() != null ? plan.getAssessmentMethod() : "");
            data.put("qualityMeasures", plan.getQualityMeasures() != null ? plan.getQualityMeasures() : "");
            data.put("labCenterOpinion", plan.getLabCenterOpinion() != null ? plan.getLabCenterOpinion() : "");
            data.put("departmentOpinion", plan.getDepartmentOpinion() != null ? plan.getDepartmentOpinion() : "");
            result.add(data);
        }
        
        if (result.isEmpty()) {
            result.add(createEmptyData(getDefaultFields("trainingPlan")));
        }
        
        return result;
    }

    private String getCourseName(Integer courseId) {
        if (courseId != null) {
            Course course = courseService.getById(courseId);
            if (course != null) {
                return course.getCourseName() != null ? course.getCourseName() : "";
            }
        }
        return "";
    }

    private String getOrganizationName(Integer organizationId) {
        if (organizationId != null) {
            Organization org = organizationService.getById(organizationId);
            if (org != null) {
                return org.getName() != null ? org.getName() : "";
            }
        }
        return "";
    }

    private Map<String, Object> createEmptyData(List<TemplateField> fields) {
        Map<String, Object> data = new HashMap<>();
        for (TemplateField field : fields) {
            data.put(field.getDataKey(), "");
        }
        return data;
    }

    private XWPFDocument createWordDocument(String title, String semesterInfo, 
                                         List<TemplateField> fields, List<Map<String, Object>> dataList) {
        XWPFDocument document = new XWPFDocument();

        addTitleParagraph(document, "附件1：");
        addTitleParagraph(document, "院、系（中心）" + semesterInfo);
        addTitleParagraph(document, title);

        int rowCount = Math.max(dataList.size() + 1, 20);
        XWPFTable table = document.createTable(rowCount, fields.size());
        
        XWPFTableRow headerRow = table.getRow(0);
        for (int i = 0; i < fields.size(); i++) {
            XWPFTableCell cell = headerRow.getCell(i);
            if (cell == null) {
                cell = headerRow.createCell();
            }
            cell.setText(fields.get(i).getFieldName());
            setCellStyle(cell, true);
            if (fields.get(i).getWidth() != null) {
                cell.getCTTc().addNewTcPr().addNewTcW().setW(fields.get(i).getWidth());
            }
        }

        for (int i = 0; i < dataList.size(); i++) {
            XWPFTableRow row = table.getRow(i + 1);
            Map<String, Object> data = dataList.get(i);
            for (int j = 0; j < fields.size(); j++) {
                XWPFTableCell cell = row.getCell(j);
                if (cell == null) {
                    cell = row.createCell();
                }
                Object value = data.get(fields.get(j).getDataKey());
                setCellValue(cell, value != null ? value.toString() : "");
                if (fields.get(j).getWidth() != null) {
                    cell.getCTTc().addNewTcPr().addNewTcW().setW(fields.get(j).getWidth());
                }
            }
        }

        for (int i = dataList.size() + 1; i < rowCount; i++) {
            XWPFTableRow row = table.getRow(i);
            for (int j = 0; j < fields.size(); j++) {
                XWPFTableCell cell = row.getCell(j);
                if (cell == null) {
                    cell = row.createCell();
                }
                setCellValue(cell, "");
                if (fields.get(j).getWidth() != null) {
                    cell.getCTTc().addNewTcPr().addNewTcW().setW(fields.get(j).getWidth());
                }
            }
        }

        addFooterParagraphs(document);

        return document;
    }

    private void addTitleParagraph(XWPFDocument document, String text) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun run = paragraph.createRun();
        run.setText(text);
        run.setFontSize(14);
        run.setFontFamily("宋体");
        run.setBold(true);
    }

    private void addFooterParagraphs(XWPFDocument document) {
        XWPFParagraph paragraph1 = document.createParagraph();
        XWPFRun run1 = paragraph1.createRun();
        run1.setText("填表人签名：________________________        年    月    日");
        run1.setFontSize(12);
        run1.setFontFamily("宋体");

        XWPFParagraph paragraph2 = document.createParagraph();
        XWPFRun run2 = paragraph2.createRun();
        run2.setText("院系（中心）盖章：");
        run2.setFontSize(12);
        run2.setFontFamily("宋体");
    }

    private void setCellStyle(XWPFTableCell cell, boolean isHeader) {
        XWPFParagraph paragraph = cell.getParagraphs().get(0);
        if (paragraph == null) {
            paragraph = cell.addParagraph();
        }
        paragraph.setAlignment(ParagraphAlignment.CENTER);
        
        XWPFRun run = paragraph.createRun();
        if (isHeader) {
            run.setBold(true);
        }
        run.setFontSize(10);
        run.setFontFamily("宋体");
    }

    private void setCellValue(XWPFTableCell cell, String value) {
        cell.removeParagraph(0);
        XWPFParagraph paragraph = cell.addParagraph();
        paragraph.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun run = paragraph.createRun();
        run.setText(value);
        run.setFontSize(10);
        run.setFontFamily("宋体");
    }

    private void outputDocument(XWPFDocument document, String fileName, HttpServletResponse response) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        document.write(outputStream);
        document.close();

        response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        String encodedFileName = URLEncoder.encode(fileName + ".docx", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment; filename=" + encodedFileName);
        response.getOutputStream().write(outputStream.toByteArray());
    }

    public static class TemplateField {
        private String fieldName;
        private String dataKey;
        private Integer width;
        private String fieldType;

        public TemplateField() {}

        public TemplateField(String fieldName, String dataKey, Integer width) {
            this.fieldName = fieldName;
            this.dataKey = dataKey;
            this.width = width;
            this.fieldType = "text";
        }

        public String getFieldName() {
            return fieldName;
        }

        public void setFieldName(String fieldName) {
            this.fieldName = fieldName;
        }

        public String getDataKey() {
            return dataKey;
        }

        public void setDataKey(String dataKey) {
            this.dataKey = dataKey;
        }

        public Integer getWidth() {
            return width;
        }

        public void setWidth(Integer width) {
            this.width = width;
        }

        public String getFieldType() {
            return fieldType;
        }

        public void setFieldType(String fieldType) {
            this.fieldType = fieldType;
        }
    }
}
