package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.QueryPageParam;
import com.wms.common.Result;
import com.wms.entity.Equipment;
import com.wms.entity.EquipmentManagement;
import com.wms.entity.EquipmentVerification;
import com.wms.service.EquipmentManagementService;
import com.wms.service.EquipmentService;
import com.wms.service.EquipmentVerificationService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/equipment")
public class EquipmentController {

    @Autowired
    private EquipmentService equipmentService;
    
    @Autowired
    private EquipmentManagementService equipmentManagementService;
    
    @Autowired
    private EquipmentVerificationService equipmentVerificationService;

    @GetMapping("/list")
    public List<Equipment> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Equipment::getIsDeleted, 0);
        if (StringUtils.isNotBlank(category)) wrapper.eq(Equipment::getCategory, category);
        if (StringUtils.isNotBlank(location)) wrapper.like(Equipment::getLocation, location);
        if (StringUtils.isNotBlank(brand)) wrapper.like(Equipment::getBrand, brand);
        if (status != null) wrapper.eq(Equipment::getStatus, status);
        return equipmentService.list(wrapper);
    }

    @GetMapping("/availableCount")
    public Result availableCount(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String brand) {
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Equipment::getIsDeleted, 0).eq(Equipment::getStatus, 0);
        if (StringUtils.isNotBlank(category)) wrapper.eq(Equipment::getCategory, category);
        if (StringUtils.isNotBlank(location)) wrapper.like(Equipment::getLocation, location);
        if (StringUtils.isNotBlank(brand)) wrapper.like(Equipment::getBrand, brand);
        return Result.suc(Map.of("availableCount", equipmentService.count(wrapper)));
    }

    @GetMapping("/{id}")
    public Result findById(@PathVariable Integer id) {
        Equipment equipment = equipmentService.getById(id);
        return equipment != null ? Result.suc(equipment) : Result.fail();
    }

    @PostMapping("/save")
    public Result save(@RequestBody Equipment equipment) {
        if (StringUtils.isBlank(equipment.getAssetNo())) {
            return Result.fail("资产编号不能为空");
        }
        if (StringUtils.isBlank(equipment.getName())) {
            return Result.fail("设备名称不能为空");
        }
        if (StringUtils.isBlank(equipment.getModel())) {
            return Result.fail("型号不能为空");
        }
        if (StringUtils.isBlank(equipment.getCategory())) {
            return Result.fail("类别不能为空");
        }
        if (StringUtils.isBlank(equipment.getUnit())) {
            return Result.fail("计量单位不能为空");
        }
        if (equipment.getPurchaseDate() == null) {
            return Result.fail("购入日期不能为空");
        }

        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Equipment::getAssetNo, equipment.getAssetNo());
        if (equipmentService.list(wrapper).size() > 0) {
            return Result.fail("资产编号已存在");
        }

        if (equipment.getStatus() == null) {
            equipment.setStatus(0);
        }

        equipment.setCreateTime(LocalDateTime.now());
        equipment.setUpdateTime(LocalDateTime.now());
        equipment.setIsDeleted(0);

        boolean success = equipmentService.save(equipment);
        if (success) {
            try {
                // 通过assetNo查询刚插入的设备ID
                LambdaQueryWrapper<Equipment> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(Equipment::getAssetNo, equipment.getAssetNo());
                Equipment savedEquipment = equipmentService.getOne(queryWrapper);
                
                if (savedEquipment != null && savedEquipment.getId() != null) {
                    Integer equipmentId = savedEquipment.getId();
                    System.out.println("设备保存成功, ID: " + equipmentId);
                    
                    EquipmentManagement management = new EquipmentManagement();
                    management.setEquipmentId(equipmentId);
                    management.setAssetNo(equipment.getAssetNo());
                    management.setStatus(equipment.getStatus() != null ? equipment.getStatus() : 0);
                    management.setQuantity(equipment.getQuantity() != null ? equipment.getQuantity() : 1);
                    management.setLocation(equipment.getLocation());
                    management.setResponsiblePerson(equipment.getResponsiblePerson());
                    management.setCreateTime(LocalDateTime.now());
                    management.setUpdateTime(LocalDateTime.now());
                    
                    boolean mgSuccess = equipmentManagementService.save(management);
                    if (mgSuccess) {
                        System.out.println("设备管理记录创建成功: equipment_id=" + equipmentId);
                        return Result.suc();
                    } else {
                        System.err.println("设备管理记录创建失败（返回false）: equipment_id=" + equipmentId);
                        return Result.fail("设备保存成功，但管理记录创建失败");
                    }
                } else {
                    System.err.println("设备保存成功但无法获取ID");
                    return Result.fail("设备保存成功，但无法获取设备ID");
                }
            } catch (Exception e) {
                System.err.println("创建设备管理记录异常: " + e.getMessage());
                e.printStackTrace();
                return Result.fail("设备保存成功，但管理记录创建失败: " + e.getMessage());
            }
        } else {
            System.err.println("设备保存失败");
            return Result.fail("设备保存失败");
        }
    }

    @PostMapping("/update")
    public Result update(@RequestBody Equipment equipment) {
        if (equipment.getId() == null) {
            return Result.fail("设备ID不能为空");
        }

        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Equipment::getAssetNo, equipment.getAssetNo())
                .ne(Equipment::getId, equipment.getId());
        if (equipmentService.list(wrapper).size() > 0) {
            return Result.fail("资产编号已存在");
        }

        equipment.setUpdateTime(LocalDateTime.now());
        boolean success = equipmentService.updateById(equipment);
        
        if (success) {
            syncEquipmentManagement(equipment);
        }
        
        return success ? Result.suc() : Result.fail();
    }
    
    private void syncEquipmentManagement(Equipment equipment) {
        LambdaQueryWrapper<EquipmentManagement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EquipmentManagement::getEquipmentId, equipment.getId());
        List<EquipmentManagement> managedList = equipmentManagementService.list(wrapper);
        
        for (EquipmentManagement mg : managedList) {
            mg.setStatus(equipment.getStatus());
            mg.setQuantity(equipment.getQuantity());
            mg.setLocation(equipment.getLocation());
            mg.setResponsiblePerson(equipment.getResponsiblePerson());
            mg.setUpdateTime(LocalDateTime.now());
            equipmentManagementService.updateById(mg);
        }
    }

    @GetMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        try {
            // 先查询设备信息获取 asset_no
            Equipment equipment = equipmentService.getById(id);
            if (equipment != null && equipment.getAssetNo() != null) {
                // 删除检定提醒记录
                LambdaQueryWrapper<EquipmentVerification> verificationWrapper = new LambdaQueryWrapper<>();
                verificationWrapper.eq(EquipmentVerification::getAssetNo, equipment.getAssetNo());
                equipmentVerificationService.remove(verificationWrapper);
            }
            
            // 删除设备管理记录
            LambdaQueryWrapper<EquipmentManagement> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(EquipmentManagement::getEquipmentId, id);
            equipmentManagementService.remove(wrapper);
            
            // 再删除设备主表记录
            boolean success = equipmentService.removeById(id);
            return success ? Result.suc() : Result.fail();
        } catch (Exception e) {
            System.err.println("删除设备失败: " + e.getMessage());
            e.printStackTrace();
            return Result.fail("删除设备失败: " + e.getMessage());
        }
    }

    @PostMapping("/listPage")
    public Result listPage(@RequestBody QueryPageParam query) {
        Page<Equipment> page = new Page<>();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());

        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();

        if (query.getParam() != null) {
            String assetNo = (String) query.getParam().get("assetNo");
            String name = (String) query.getParam().get("name");
            String model = (String) query.getParam().get("model");
            String category = (String) query.getParam().get("category");
            String status = (String) query.getParam().get("status");
            String department = (String) query.getParam().get("department");
            String location = (String) query.getParam().get("location");
            String responsiblePerson = (String) query.getParam().get("responsiblePerson");

            if (StringUtils.isNotBlank(assetNo) && !"null".equals(assetNo)) {
                wrapper.like(Equipment::getAssetNo, assetNo);
            }
            if (StringUtils.isNotBlank(name) && !"null".equals(name)) {
                wrapper.like(Equipment::getName, name);
            }
            if (StringUtils.isNotBlank(model) && !"null".equals(model)) {
                wrapper.like(Equipment::getModel, model);
            }
            if (StringUtils.isNotBlank(category) && !"null".equals(category)) {
                wrapper.eq(Equipment::getCategory, category);
            }
            if (StringUtils.isNotBlank(status) && !"null".equals(status)) {
                wrapper.eq(Equipment::getStatus, status);
            }
            if (StringUtils.isNotBlank(department) && !"null".equals(department)) {
                wrapper.like(Equipment::getDepartment, department);
            }
            if (StringUtils.isNotBlank(location) && !"null".equals(location)) {
                wrapper.like(Equipment::getLocation, location);
            }
            if (StringUtils.isNotBlank(responsiblePerson) && !"null".equals(responsiblePerson)) {
                wrapper.like(Equipment::getResponsiblePerson, responsiblePerson);
            }
        }

        wrapper.eq(Equipment::getIsDeleted, 0);
        wrapper.orderByDesc(Equipment::getCreateTime);

        IPage result = equipmentService.page(page, wrapper);
        return Result.suc(result.getRecords(), result.getTotal());
    }

    @GetMapping("/checkAssetNo")
    public Result checkAssetNo(@RequestParam String assetNo) {
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Equipment::getAssetNo, assetNo);
        boolean exists = equipmentService.list(wrapper).size() > 0;
        return Result.suc(exists);
    }

    @PostMapping("/changeStatus")
    public Result changeStatus(@RequestBody Map<String, Object> params) {
        Integer id = (Integer) params.get("id");
        Integer newStatus = (Integer) params.get("newStatus");
        
        if (id == null || newStatus == null) {
            return Result.fail("参数不能为空");
        }

        Equipment equipment = equipmentService.getById(id);
        if (equipment == null) {
            return Result.fail("设备不存在");
        }

        int oldStatus = equipment.getStatus();
        
        if (!isValidStatusChange(oldStatus, newStatus)) {
            return Result.fail("无效的状态变更");
        }

        equipment.setStatus(newStatus);
        equipment.setUpdateTime(LocalDateTime.now());
        
        boolean success = equipmentService.updateById(equipment);
        
        if (success) {
            syncEquipmentManagement(equipment);
        }
        
        return success ? Result.suc() : Result.fail();
    }

    private boolean isValidStatusChange(int oldStatus, int newStatus) {
        return switch (oldStatus) {
            case 0 -> newStatus == 3;
            case 1 -> newStatus == 4 || newStatus == 5;
            case 2 -> false;
            case 3 -> newStatus == 0;
            case 4 -> newStatus == 1 || newStatus == 0;
            case 5, 6 -> false;
            default -> false;
        };
    }

    @GetMapping("/getAvailableOperations/{status}")
    public Result getAvailableOperations(@PathVariable Integer status) {
        List<Map<String, Object>> operations = new ArrayList<>();
        
        switch (status) {
            case 0:
                operations.add(Map.of("value", 3, "label", "借出"));
                break;
            case 1:
                operations.add(Map.of("value", 4, "label", "送修"));
                operations.add(Map.of("value", 5, "label", "报废"));
                break;
            case 2:
                break;
            case 3:
                operations.add(Map.of("value", 0, "label", "在库-可用"));
                break;
            case 4:
                operations.add(Map.of("value", 1, "label", "在库-待维修"));
                operations.add(Map.of("value", 0, "label", "在库-可用"));
                break;
            case 5, 6:
                break;
        }
        
        return Result.suc(operations);
    }

    @GetMapping("/getStatusOptions")
    public Result getStatusOptions() {
        List<Map<String, Object>> options = List.of(
            Map.of("value", 0, "label", "在库-可用"),
            Map.of("value", 1, "label", "在库-待维修"),
            Map.of("value", 2, "label", "在库-已预约"),
            Map.of("value", 3, "label", "借出"),
            Map.of("value", 4, "label", "送修"),
            Map.of("value", 5, "label", "报废"),
            Map.of("value", 6, "label", "丢失")
        );
        return Result.suc(options);
    }

    @GetMapping("/downloadTemplate")
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode("设备导入模板", "UTF-8") + ".xlsx");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Expires", "0");
        
        try (OutputStream outputStream = response.getOutputStream();
             Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("设备信息");
            
            String[] headers = {"资产编号*", "设备名称*", "型号*", "类别*", "计量单位*", "库存数量", "购入日期*", "品牌", "序列号", "规格", "价格", "经费来源", "使用年限", "供应商", "保修期", "存放位置", "责任人", "所属部门", "是否重要设备", "标签", "备注"};
            
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                sheet.setColumnWidth(i, 4000);
            }
            
            workbook.write(outputStream);
            outputStream.flush();
        }
    }

    @PostMapping("/import")
    public Result importEquipment(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.fail("请上传文件");
        }
        
        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            return Result.fail("请上传Excel文件(.xlsx或.xls)");
        }

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet.getPhysicalNumberOfRows() < 2) {
                return Result.fail("Excel文件中没有数据");
            }

            List<Equipment> equipmentList = new ArrayList<>();
            List<String> errors = new ArrayList<>();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    String assetNo = getCellValue(row.getCell(0));
                    String name = getCellValue(row.getCell(1));
                    String model = getCellValue(row.getCell(2));
                    String category = getCellValue(row.getCell(3));
                    String unit = getCellValue(row.getCell(4));
                    String quantityStr = getCellValue(row.getCell(5));
                    String purchaseDateStr = getCellValue(row.getCell(6));

                    if (assetNo == null || assetNo.trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：资产编号不能为空");
                        continue;
                    }
                    if (name == null || name.trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：设备名称不能为空");
                        continue;
                    }
                    if (model == null || model.trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：型号不能为空");
                        continue;
                    }
                    if (category == null || category.trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：类别不能为空");
                        continue;
                    }
                    if (unit == null || unit.trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：计量单位不能为空");
                        continue;
                    }
                    if (purchaseDateStr == null || purchaseDateStr.trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：购入日期不能为空");
                        continue;
                    }

                    LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(Equipment::getAssetNo, assetNo);
                    if (equipmentService.list(wrapper).size() > 0) {
                        errors.add("第" + (i + 1) + "行：资产编号" + assetNo + "已存在");
                        continue;
                    }

                    Equipment equipment = new Equipment();
                    equipment.setAssetNo(assetNo);
                    equipment.setName(name);
                    equipment.setModel(model);
                    equipment.setCategory(category);
                    equipment.setUnit(unit);
                    if (quantityStr != null && !quantityStr.trim().isEmpty()) {
                        try {
                            equipment.setQuantity(Integer.parseInt(quantityStr.trim()));
                        } catch (NumberFormatException ignored) {}
                    }
                    equipment.setPurchaseDate(LocalDate.parse(purchaseDateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                    
                    if (row.getCell(7) != null) equipment.setBrand(getCellValue(row.getCell(7)));
                    if (row.getCell(8) != null) equipment.setSerialNumber(getCellValue(row.getCell(8)));
                    if (row.getCell(9) != null) equipment.setSpecification(getCellValue(row.getCell(9)));
                    if (row.getCell(10) != null) {
                        try {
                            equipment.setPrice(new java.math.BigDecimal(getCellValue(row.getCell(10))));
                        } catch (NumberFormatException ignored) {}
                    }
                    if (row.getCell(11) != null) equipment.setFundSource(getCellValue(row.getCell(11)));
                    if (row.getCell(12) != null) {
                        try {
                            equipment.setServiceLife(Integer.parseInt(getCellValue(row.getCell(12))));
                        } catch (NumberFormatException ignored) {}
                    }
                    if (row.getCell(13) != null) equipment.setSupplier(getCellValue(row.getCell(13)));
                    if (row.getCell(14) != null) equipment.setWarrantyPeriod(getCellValue(row.getCell(14)));
                    if (row.getCell(15) != null) equipment.setLocation(getCellValue(row.getCell(15)));
                    if (row.getCell(16) != null) equipment.setResponsiblePerson(getCellValue(row.getCell(16)));
                    if (row.getCell(17) != null) equipment.setDepartment(getCellValue(row.getCell(17)));
                    if (row.getCell(18) != null) equipment.setIsImportant(Integer.parseInt(getCellValue(row.getCell(18))));
                    if (row.getCell(19) != null) equipment.setTags(getCellValue(row.getCell(19)));
                    if (row.getCell(20) != null) equipment.setDescription(getCellValue(row.getCell(20)));
                    
                    equipment.setStatus(0);
                    equipment.setCreateTime(LocalDateTime.now());
                    equipment.setUpdateTime(LocalDateTime.now());
                    equipment.setIsDeleted(0);
                    
                    equipmentList.add(equipment);
                } catch (Exception e) {
                    errors.add("第" + (i + 1) + "行：解析失败 - " + e.getMessage());
                }
            }

            if (!errors.isEmpty() && equipmentList.isEmpty()) {
                return Result.fail("导入失败：\n" + String.join("\n", errors));
            }

            if (!equipmentList.isEmpty()) {
                equipmentService.saveBatch(equipmentList);
                
                // 为每个导入的设备创建设备管理记录
                for (Equipment equipment : equipmentList) {
                    try {
                        // 通过assetNo查询刚插入的设备ID
                        LambdaQueryWrapper<Equipment> queryWrapper = new LambdaQueryWrapper<>();
                        queryWrapper.eq(Equipment::getAssetNo, equipment.getAssetNo());
                        Equipment savedEquipment = equipmentService.getOne(queryWrapper);
                        
                        if (savedEquipment != null && savedEquipment.getId() != null) {
                            EquipmentManagement management = new EquipmentManagement();
                            management.setEquipmentId(savedEquipment.getId());
                            management.setAssetNo(savedEquipment.getAssetNo());
                            management.setStatus(equipment.getStatus() != null ? equipment.getStatus() : 0);
                            management.setQuantity(equipment.getQuantity() != null ? equipment.getQuantity() : 1);
                            management.setLocation(equipment.getLocation());
                            management.setResponsiblePerson(equipment.getResponsiblePerson());
                            management.setCreateTime(LocalDateTime.now());
                            management.setUpdateTime(LocalDateTime.now());
                            equipmentManagementService.save(management);
                            System.out.println("批量导入创建设备管理记录成功：equipment_id=" + savedEquipment.getId());
                        }
                    } catch (Exception e) {
                        System.err.println("批量导入创建设备管理记录失败：" + e.getMessage());
                        e.printStackTrace();
                    }
                }
            }

            String message = "成功导入" + equipmentList.size() + "条设备信息";
            if (!errors.isEmpty()) {
                message += "，有" + errors.size() + "条失败：\n" + String.join("\n", errors);
            }
            
            return Result.suc(message);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("导入失败：" + e.getMessage());
        }
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> null;
        };
    }
}