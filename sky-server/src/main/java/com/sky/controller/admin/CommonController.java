package com.sky.controller.admin;

import com.sky.constant.MessageConstant;
import com.sky.result.Result;
import com.sky.service.StorageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.UUID;

import com.sky.annotation.RateLimit;

import org.springframework.beans.factory.annotation.Autowired;

/**
 * 通用接口
 */
@Slf4j
@RestController
@RequestMapping("/admin/common")
@Api(tags = "通用接口")
public class CommonController {


    @Autowired
    private StorageService storageService;


    @Value("${sky.upload.path}")
    private String uploadPath;

    @Value("${sky.upload.url-prefix}")
    private String urlPrefix;



    /**
     * 文件上传
     *
     * @param file
     * @return
     */
    @PostMapping("/upload")
    @ApiOperation("文件上传")

    @RateLimit(limit = 20, window = 60, key = "file_upload")

    public Result<String> upload(MultipartFile file) {
        log.info("文件上传：{}", file);

        if (file == null || file.isEmpty()) {
            return Result.error(MessageConstant.UPLOAD_FAILED);
        }

        try {
            // 原始文件名
            String originalFilename = file.getOriginalFilename();
            // 截取原始文件的后缀名，防止文件名为空或不含点
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            // 构造新文件名
            String objectName = UUID.randomUUID().toString() + extension;

            // 确保上传目录存在
            File dir = new File(uploadPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 保存到本地磁盘
            File dest = new File(dir, objectName);
            file.transferTo(dest);

            // 拼接可通过静态资源映射访问的 URL
            String filePath = urlPrefix + objectName;
            log.info("文件保存到本地：{}，访问地址：{}", dest.getAbsolutePath(), filePath);
            return Result.success(filePath);
        } catch (IOException e) {
            log.error("文件上传失败：{}", e);
        }
        return Result.error(MessageConstant.UPLOAD_FAILED);
    }

    @GetMapping("/download")
    @ApiOperation("文件下载")
    public void download(@RequestParam String fileUrl, HttpServletResponse response) throws IOException {
        String objectName = storageService.getObjectName(fileUrl);
        if (objectName == null || objectName.contains("..")) {
            response.setStatus(400);
            return;
        }
        File file = new File(uploadPath, objectName);
        if (!file.exists()) {
            response.setStatus(404);
            return;
        }
        String fileName = file.getName();
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + URLEncoder.encode(fileName, "UTF-8") + "\"");
        FileCopyUtils.copy(new FileInputStream(file), response.getOutputStream());
    }
}
