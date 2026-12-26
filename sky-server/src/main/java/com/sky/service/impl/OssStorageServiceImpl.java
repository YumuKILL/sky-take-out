package com.sky.service.impl;

import com.sky.service.StorageService;
import com.sky.utils.AliOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Service
@ConditionalOnProperty(name = "sky.storage.type", havingValue = "oss")
public class OssStorageServiceImpl implements StorageService {

    @Autowired
    private AliOssUtil aliOssUtil;

    @Override
    public String upload(byte[] bytes, String originalFilename) throws IOException {
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String objectName = UUID.randomUUID().toString() + ext;
        return aliOssUtil.upload(bytes, objectName);
    }

    @Override
    public void delete(String fileUrl) {
        // 需要 AliOssUtil 提供 delete 方法，或用 OSS SDK 直接删
        log.warn("OSS 删除未实现，fileUrl={}", fileUrl);
    }

    @Override
    public String getObjectName(String fileUrl) {
        if (fileUrl == null) return null;
        return fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
    }
}