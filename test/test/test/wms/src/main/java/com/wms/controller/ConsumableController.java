package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.QueryPageParam;
import com.wms.common.Result;
import com.wms.entity.Consumable;
import com.wms.service.ConsumableService;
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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/consumable")
public class ConsumableController {

    @Autowired
    private ConsumableService consumableService;

    @GetMapping("/list")
    public Result list() {
        LambdaQueryWrapper<Consumable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consumable::getIsDeleted, 0);
        return Result.suc(consumableService.list(wrapper));
    }

    @GetMapping("/{id}")
    public Result findById(@PathVariable Integer id) {
        Consumable c = consumableService.getById(id);
        return c != null ? Result.suc(c) : Result.fail();
    }

    @PostMapping("/save")
    public Result save(@RequestBody Consumable consumable) {
        if (StringUtils.isBlank(consumable.getCode())) {
            return Result.fail("耗材编号不能为空");
        }
        if (StringUtils.isBlank(consumable.getName())) {
            return Result.fail("耗材名称不能为空");
        }
        if (StringUtils.isBlank(consumable.getUnit())) {
            return Result.fail("单位不能为空");
        }

        LambdaQueryWrapper<Consumable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consumable::getCode, consumable.getCode());
        if (consumableService.list(wrapper).size() > 0) {
            return Result.fail("耗材编号已存在");
        }

        if (consumable.getStatus() == null) consumable.setStatus(0);
        if (consumable.getCurrentStock() == null) consumable.setCurrentStock(0);
        if (consumable.getSafetyStock() == null) consumable.setSafetyStock(0);
        consumable.setIsDeleted(0);
        consumable.setCreateTime(LocalDateTime.now());
        consumable.setUpdateTime(LocalDateTime.now());

        return consumableService.save(consumable) ? Result.suc() : Result.fail();
    }

    @PostMapping("/update")
    public Result update(@RequestBody Consumable consumable) {
        if (consumable.getId() == null) {
            return Result.fail("ID不能为空");
        }

        LambdaQueryWrapper<Consumable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consumable::getCode, consumable.getCode())
               .ne(Consumable::getId, consumable.getId());
        if (consumableService.list(wrapper).size() > 0) {
            return Result.fail("耗材编号已存在");
        }

        consumable.setUpdateTime(LocalDateTime.now());
        return consumableService.updateById(consumable) ? Result.suc() : Result.fail();
    }

    @GetMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        Consumable c = consumableService.getById(id);
        if (c == null) {
            return Result.fail("记录不存在");
        }
        c.setIsDeleted(1);
        c.setUpdateTime(LocalDateTime.now());
        return consumableService.updateById(c) ? Result.suc() : Result.fail();
    }

    @PostMapping("/listPage")
    public Result listPage(@RequestBody QueryPageParam query) {
        Page<Consumable> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<Consumable> wrapper = new LambdaQueryWrapper<>();

        if (query.getParam() != null) {
            String code = getString(query.getParam(), "code");
            String name = getString(query.getParam(), "name");
            String category = getString(query.getParam(), "category");
            String status = getString(query.getParam(), "status");

            if (StringUtils.isNotBlank(code)) wrapper.like(Consumable::getCode, code);
            if (StringUtils.isNotBlank(name)) wrapper.like(Consumable::getName, name);
            if (StringUtils.isNotBlank(category)) wrapper.eq(Consumable::getCategory, category);
            if (StringUtils.isNotBlank(status)) wrapper.eq(Consumable::getStatus, status);
        }

        wrapper.eq(Consumable::getIsDeleted, 0);
        wrapper.orderByDesc(Consumable::getCreateTime);

        IPage<Consumable> result = consumableService.page(page, wrapper);
        return Result.suc(result.getRecords(), result.getTotal());
    }

    @GetMapping("/checkCode")
    public Result checkCode(@RequestParam String code) {
        LambdaQueryWrapper<Consumable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consumable::getCode, code);
        boolean exists = consumableService.list(wrapper).size() > 0;
        return Result.suc(exists);
    }

    @GetMapping("/downloadTemplate")
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition",
                "attachment;filename=" + URLEncoder.encode("耗材导入模板", "UTF-8") + ".xlsx");

        try (OutputStream os = response.getOutputStream();
             Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("耗材信息");
            String[] headers = {"耗材编号*", "耗材名称*", "分类", "规格", "单位*", "品牌",
                    "安全库存", "当前库存", "存放位置", "单价", "描述"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
                sheet.setColumnWidth(i, 4000);
            }
            wb.write(os);
            os.flush();
        }
    }

    @PostMapping("/import")
    public Result importConsumables(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.fail("请上传文件");
        }

        try (InputStream is = file.getInputStream();
             Workbook wb = WorkbookFactory.create(is)) {
            Sheet sheet = wb.getSheetAt(0);
            if (sheet.getPhysicalNumberOfRows() < 2) {
                return Result.fail("Excel文件中没有数据");
            }

            List<Consumable> list = new ArrayList<>();
            List<String> errors = new ArrayList<>();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                try {
                    String code = getCellValue(row.getCell(0));
                    String name = getCellValue(row.getCell(1));
                    String unit = getCellValue(row.getCell(4));

                    if (code == null || code.trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：耗材编号不能为空");
                        continue;
                    }
                    if (name == null || name.trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：耗材名称不能为空");
                        continue;
                    }
                    if (unit == null || unit.trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：单位不能为空");
                        continue;
                    }

                    LambdaQueryWrapper<Consumable> ck = new LambdaQueryWrapper<>();
                    ck.eq(Consumable::getCode, code);
                    if (consumableService.list(ck).size() > 0) {
                        errors.add("第" + (i + 1) + "行：编号" + code + "已存在");
                        continue;
                    }

                    Consumable c = new Consumable();
                    c.setCode(code);
                    c.setName(name);
                    c.setUnit(unit);
                    if (row.getCell(2) != null) c.setCategory(getCellValue(row.getCell(2)));
                    if (row.getCell(3) != null) c.setSpecification(getCellValue(row.getCell(3)));
                    if (row.getCell(5) != null) c.setBrand(getCellValue(row.getCell(5)));
                    if (row.getCell(6) != null) {
                        try { c.setSafetyStock((int) Double.parseDouble(getCellValue(row.getCell(6)))); } catch (NumberFormatException ignored) {}
                    }
                    if (row.getCell(7) != null) {
                        try { c.setCurrentStock((int) Double.parseDouble(getCellValue(row.getCell(7)))); } catch (NumberFormatException ignored) {}
                    }
                    if (row.getCell(8) != null) c.setLocation(getCellValue(row.getCell(8)));
                    if (row.getCell(9) != null) {
                        try { c.setPrice(new java.math.BigDecimal(getCellValue(row.getCell(9)))); } catch (NumberFormatException ignored) {}
                    }
                    if (row.getCell(10) != null) c.setDescription(getCellValue(row.getCell(10)));

                    c.setStatus(0);
                    c.setIsDeleted(0);
                    c.setCreateTime(LocalDateTime.now());
                    c.setUpdateTime(LocalDateTime.now());
                    if (c.getCurrentStock() == null) c.setCurrentStock(0);
                    if (c.getSafetyStock() == null) c.setSafetyStock(0);
                    list.add(c);
                } catch (Exception e) {
                    errors.add("第" + (i + 1) + "行：解析失败 - " + e.getMessage());
                }
            }

            if (!errors.isEmpty() && list.isEmpty()) {
                return Result.fail("导入失败：\n" + String.join("\n", errors));
            }
            if (!list.isEmpty()) {
                consumableService.saveBatch(list);
            }

            String msg = "成功导入" + list.size() + "条";
            if (!errors.isEmpty()) {
                msg += "，有" + errors.size() + "条失败：\n" + String.join("\n", errors);
            }
            return Result.suc(msg);
        } catch (Exception e) {
            return Result.fail("导入失败：" + e.getMessage());
        }
    }

    @GetMapping("/lowStockList")
    public Result lowStockList() {
        LambdaQueryWrapper<Consumable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consumable::getIsDeleted, 0)
               .eq(Consumable::getStatus, 0)
               .apply("current_stock <= safety_stock AND safety_stock > 0");
        return Result.suc(consumableService.list(wrapper));
    }

    @GetMapping("/summary")
    public Result summary() {
        LambdaQueryWrapper<Consumable> all = new LambdaQueryWrapper<>();
        all.eq(Consumable::getIsDeleted, 0);
        long totalTypes = consumableService.count(all);

        LambdaQueryWrapper<Consumable> low = new LambdaQueryWrapper<>();
        low.eq(Consumable::getIsDeleted, 0)
           .eq(Consumable::getStatus, 0)
           .apply("current_stock <= safety_stock AND safety_stock > 0");
        long lowStockCount = consumableService.count(low);

        Map<String, Object> result = new HashMap<>();
        result.put("totalTypes", totalTypes);
        result.put("lowStockCount", lowStockCount);
        return Result.suc(result);
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> null;
        };
    }

    private String getString(Map<String, Object> param, String key) {
        Object val = param.get(key);
        return val != null ? val.toString() : null;
    }
}
