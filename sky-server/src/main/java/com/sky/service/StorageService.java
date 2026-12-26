package com.sky.service;

import java.io.IOException;

public interface StorageService {

    /**
     * 上传文件
     * @param bytes 文件内容
     * @param originalFilename 原始文件名（用于取扩展名）
     * @return 可访问的 URL
     */
    String upload(byte[] bytes, String originalFilename) throws IOException;

    /**
     * 删除文件
     * @param fileUrl 上传时返回的 URL
     */
    void delete(String fileUrl);

    /**
     * 根据 URL 取磁盘/对象文件名
     */
    String getObjectName(String fileUrl);
}