package com.sky.task;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

@Slf4j
@Component
public class FileCleanTask {

    @Value("${sky.upload.path}")
    private String uploadPath;

    @Value("${sky.upload.keep-days:7}")
    private int keepDays;

    /**
     * 每天凌晨 3 点清理超过 keepDays 的日期目录
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanExpired() {
        File root = new File(uploadPath);
        if (!root.exists()) return;
        LocalDate expire = LocalDate.now().minusDays(keepDays);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy/MM/dd");

        File[] yearDirs = root.listFiles(File::isDirectory);
        if (yearDirs == null) return;
        for (File year : yearDirs) {
            File[] monthDirs = year.listFiles(File::isDirectory);
            if (monthDirs == null) continue;
            for (File month : monthDirs) {
                File[] dayDirs = month.listFiles(File::isDirectory);
                if (dayDirs == null) continue;
                for (File day : dayDirs) {
                    String dateStr = year.getName() + "/" + month.getName() + "/" + day.getName();
                    try {
                        LocalDate d = LocalDate.parse(dateStr, fmt);
                        if (d.isBefore(expire)) {
                            deleteDir(day);
                            log.info("清理过期目录：{}", dateStr);
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }
    }

    private void deleteDir(File dir) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) deleteDir(f);
                else f.delete();
            }
        }
        dir.delete();
    }
}