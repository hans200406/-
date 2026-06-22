package com.wms.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class FileUploadController {

    @Value("${upload.path:./uploads}")
    private String uploadPath;

    @PostMapping("/upload")
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        
        if (file.isEmpty()) {
            result.put("code", 500);
            result.put("msg", "上传文件不能为空");
            return result;
        }

        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            String newFilename = UUID.randomUUID().toString() + extension;
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String datePath = sdf.format(new Date());
            
            String relativePath = "/uploads/" + datePath;
            File dir = new File(uploadPath + "/" + datePath);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            Path filePath = Paths.get(uploadPath, datePath, newFilename);
            Files.write(filePath, file.getBytes());
            
            String requestUrl = request.getRequestURL().toString();
            String baseUrl = requestUrl.substring(0, requestUrl.indexOf("/api"));
            String fileUrl = baseUrl + "/uploads/" + datePath + "/" + newFilename;
            
            result.put("code", 0);
            result.put("msg", "上传成功");
            result.put("data", Map.of(
                "url", fileUrl,
                "filename", newFilename,
                "originalFilename", originalFilename,
                "size", file.getSize()
            ));
        } catch (IOException e) {
            result.put("code", 500);
            result.put("msg", "上传失败: " + e.getMessage());
        }
        
        return result;
    }
}
