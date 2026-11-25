package com.blindbox.controller;

import com.blindbox.common.BizException;
import com.blindbox.common.LoginUser;
import com.blindbox.common.Result;
import com.blindbox.entity.SysFile;
import com.blindbox.mapper.SysFileMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 通用文件上传（需求文档 5.2 / 硬性要求 1、5）
 * 保存到项目根 uploads/<bizType>/yyyyMM/，返回可访问的相对路径；
 * 校验扩展名与大小，禁止可执行文件。
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    private static final String[] ALLOW = {".jpg", ".jpeg", ".png", ".webp", ".gif", ".pdf", ".doc", ".docx"};

    @Value("${app.upload-path}")
    private String uploadPath;

    @Resource
    private SysFileMapper fileMapper;

    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file,
                                              @RequestParam(value = "bizType", defaultValue = "common") String bizType) {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择要上传的文件");
        }
        String origin = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String ext = origin.contains(".") ? origin.substring(origin.lastIndexOf('.')).toLowerCase() : "";
        boolean ok = false;
        for (String a : ALLOW) {
            if (a.equals(ext)) {
                ok = true;
                break;
            }
        }
        if (!ok) {
            throw new BizException("只允许上传图片或文档：" + String.join(" ", ALLOW));
        }
        if (file.getSize() > 20 * 1024 * 1024) {
            throw new BizException("文件不能超过 20MB");
        }
        String month = LocalDate.now().toString().substring(0, 7).replace("-", "");
        String name = UUID.randomUUID().toString().replace("-", "") + ext;
        File dir = new File(uploadPath, bizType + "/" + month);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BizException("上传目录创建失败");
        }
        File dst = new File(dir, name);
        try {
            file.transferTo(dst);
        } catch (Exception e) {
            throw new BizException("文件保存失败：" + e.getMessage());
        }
        String url = "/uploads/" + bizType + "/" + month + "/" + name;

        SysFile record = new SysFile();
        record.setBizType(bizType);
        record.setOriginName(origin);
        record.setStoragePath(url);
        record.setFileSize(file.getSize());
        record.setMimeType(file.getContentType());
        record.setUploaderId(LoginUser.id());
        record.setCreateTime(LocalDateTime.now());
        fileMapper.insert(record);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("fileId", record.getId());
        data.put("url", url);
        data.put("name", origin);
        data.put("size", file.getSize());
        return Result.ok(data);
    }
}
