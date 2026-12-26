package com.sky.service.impl;

import com.sky.service.StorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
@ConditionalOnProperty(name = "sky.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalStorageServiceImpl implements StorageService {

    @Value("${sky.upload.path}")
    private String uploadPath;

    @Value("${sky.upload.url-prefix}")
    private String urlPrefix;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    @Override
    public String upload(byte[] bytes, String originalFilename) throws IOException {
        // 扩展名
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        }
        // 按日期分目录
        String datePath = LocalDate.now().format(DATE_FMT);
        File dir = new File(uploadPath, datePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String objectName = UUID.randomUUID().toString() + ext;
        File dest = new File(dir, objectName);
        org.springframework.util.FileCopyUtils.copy(bytes, dest);

        String url = urlPrefix + datePath + "/" + objectName;
        log.info("本地保存：{}，URL：{}", dest.getAbsolutePath(), url);
        return url;
    }

    @Override
    public void delete(String fileUrl) {
        String objectName = getObjectName(fileUrl);
        if (objectName == null) return;
        // 安全校验：禁止 .. 和绝对路径
        if (objectName.contains("..") || objectName.startsWith("/") || objectName.contains("\\")) {
            throw new IllegalArgumentException("非法文件路径");
        }
        File file = new File(uploadPath, objectName);
        if (file.exists() && file.delete()) {
            log.info("已删除本地文件：{}", file.getAbsolutePath());
        }
    }

    @Override
    public String getObjectName(String fileUrl) {
        if (fileUrl == null || !fileUrl.startsWith(urlPrefix)) return null;
        return fileUrl.substring(urlPrefix.length());
    }
}