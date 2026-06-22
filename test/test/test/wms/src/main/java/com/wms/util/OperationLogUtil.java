package com.wms.util;

import com.wms.entity.OperationLog;
import com.wms.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class OperationLogUtil {

    @Autowired
    private OperationLogService operationLogService;

    public void log(String module, String operationType, String userNo, HttpServletRequest request) {
        OperationLog log = new OperationLog();
        log.setModule(module);
        log.setOperationType(operationType);
        log.setUserNo(userNo);
        log.setRequestUrl(request != null ? request.getRequestURI() : "");
        log.setRequestMethod(request != null ? request.getMethod() : "");
        log.setIpAddress(request != null ? getClientIp(request) : "");
        log.setOperateTime(new Date());
        operationLogService.save(log);
    }

    public void log(String module, String operationType, String userNo) {
        log(module, operationType, userNo, null);
    }

    private String getClientIp(HttpServletRequest request) {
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
        // 多个代理时，第一个IP为真实IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}