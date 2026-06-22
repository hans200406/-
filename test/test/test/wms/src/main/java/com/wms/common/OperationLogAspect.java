package com.wms.common;

import com.wms.entity.OperationLog;
import com.wms.service.OperationLogService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private OperationLogService operationLogService;

    private static final Map<String, String> MODULE_MAP = new HashMap<>();
    private static final Map<String, String> OPERATION_MAP = new HashMap<>();

    static {
        MODULE_MAP.put("/user", "用户管理");
        MODULE_MAP.put("/role", "角色管理");
        MODULE_MAP.put("/permission", "权限管理");
        MODULE_MAP.put("/menu", "菜单管理");
        MODULE_MAP.put("/organization", "组织机构管理");
        MODULE_MAP.put("/department", "部门管理");
        MODULE_MAP.put("/operationLog", "操作日志");
        MODULE_MAP.put("/systemConfig", "系统配置管理");
        MODULE_MAP.put("/course", "课程管理");
        MODULE_MAP.put("/semester", "学期管理");
        MODULE_MAP.put("/major", "专业管理");
        MODULE_MAP.put("/class", "班级管理");
        MODULE_MAP.put("/task", "教学任务管理");
        MODULE_MAP.put("/section", "节次管理");
        MODULE_MAP.put("/campus", "校区管理");
        MODULE_MAP.put("/building", "楼宇管理");
        MODULE_MAP.put("/room", "房间管理");
        MODULE_MAP.put("/floorPlan", "楼层平面管理");
        MODULE_MAP.put("/holidaySchedule", "假期安排管理");
        MODULE_MAP.put("/equipmentBorrow", "设备借还管理");
        MODULE_MAP.put("/equipment", "设备管理");
        MODULE_MAP.put("/equipmentManagement", "设备管理");
        MODULE_MAP.put("/equipmentVerification", "设备检定管理");

        OPERATION_MAP.put("save", "新增");
        OPERATION_MAP.put("update", "更新");
        OPERATION_MAP.put("mod", "更新");
        OPERATION_MAP.put("saveOrMod", "更新");
        OPERATION_MAP.put("del", "删除");
        OPERATION_MAP.put("delete", "删除");
        OPERATION_MAP.put("login", "登录");
        OPERATION_MAP.put("logout", "退出");
    }

    @Around("execution(* com.wms.controller.*.*(..))")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();

        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return result;
            }
            HttpServletRequest request = attributes.getRequest();
            String requestUrl = request.getRequestURI();
            String requestMethod = request.getMethod();
            String methodName = joinPoint.getSignature().getName();

            if (requestUrl.contains("/list") || requestUrl.contains("/findBy")
                    || requestUrl.contains("/listPage") || requestUrl.contains("/tree")
                    || requestUrl.contains("/listC") || requestUrl.contains("/listP")) {
                return result;
            }

            if (requestUrl.contains("/login") || requestUrl.contains("/logout")) {
            }

            OperationLog log = new OperationLog();
            String userNo = "system";
            String curUser = request.getHeader("CurUser");
            if (curUser != null && !curUser.isEmpty()) {
                try {
                    curUser = java.net.URLDecoder.decode(curUser, "UTF-8");
                    ObjectMapper mapper = new ObjectMapper();
                    Map<String, Object> userMap = mapper.readValue(curUser, Map.class);
                    if (userMap.containsKey("no")) {
                        userNo = String.valueOf(userMap.get("no"));
                    } else if (userMap.containsKey("id")) {
                        userNo = String.valueOf(userMap.get("id"));
                    }
                } catch (Exception e) {
                }
            }
            log.setUserNo(userNo);
            log.setRequestUrl(requestUrl);
            log.setRequestMethod(requestMethod);
            log.setOperateTime(new Date());
            String realIp = getRealIp(request);
            log.setIpAddress(realIp);

            String module = getModuleName(requestUrl);
            log.setModule(module);

            String operationType = getOperationType(methodName);
            log.setOperationType(operationType);

            operationLogService.save(log);
        } catch (Exception e) {
        }

        return result;
    }

    private String getModuleName(String requestUrl) {
        for (Map.Entry<String, String> entry : MODULE_MAP.entrySet()) {
            if (requestUrl.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        String[] parts = requestUrl.split("/");
        if (parts.length > 1) {
            return parts[1] + "模块";
        }
        return "未知模块";
    }

    private String getOperationType(String methodName) {
        for (Map.Entry<String, String> entry : OPERATION_MAP.entrySet()) {
            if (methodName.equalsIgnoreCase(entry.getKey())) {
                return entry.getValue();
            }
        }
        if (methodName.startsWith("add") || methodName.startsWith("create") || methodName.startsWith("insert")) {
            return "新增";
        }
        if (methodName.startsWith("remove") || methodName.startsWith("del")) {
            return "删除";
        }
        if (methodName.startsWith("update") || methodName.startsWith("edit") || methodName.startsWith("modify")) {
            return "更新";
        }
        return "查询";
    }

    private String getRealIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}