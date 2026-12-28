package com.sky.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * 订单号生成器
 * 格式：yyyyMMdd + 6位当日序列，如 20261228000001
 * Redis 不可用时降级为 yyyyMMddHHmmss + 4位随机
 */
@Slf4j
@Component
public class OrderNumberGenerator {

    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter FULL_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final String SEQ_KEY_PREFIX = "order:seq:";

    @Autowired(required = false)
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 生成订单号
     */
    public String generate() {
        String day = LocalDate.now().format(DAY_FMT);

        if (stringRedisTemplate != null) {
            try {
                String key = SEQ_KEY_PREFIX + day;
                Long seq = stringRedisTemplate.opsForValue().increment(key);
                if (seq != null) {
                    // 第一次自增时设置过期，保留 2 天方便排查
                    if (seq == 1) {
                        stringRedisTemplate.expire(key, 2, TimeUnit.DAYS);
                    }
                    return day + String.format("%06d", seq);
                }
            } catch (Exception e) {
                log.warn("Redis 生成订单号失败，降级为随机方案：{}", e.getMessage());
            }
        }

        // 降级：时间 + 4位随机
        return LocalDateTime.now().format(FULL_FMT)
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }
}