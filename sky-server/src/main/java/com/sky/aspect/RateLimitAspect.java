package com.sky.aspect;

import com.sky.annotation.RateLimit;
import com.sky.context.BaseContext;
import com.sky.exception.RateLimitException;
import com.sky.utils.IpUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 接口限流切面：固定窗口计数
 */
@Aspect
@Component
@Slf4j
@Order(1)
public class RateLimitAspect {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint pjp, RateLimit rateLimit) throws Throwable {
        String identity;
        if (rateLimit.type() == RateLimit.LimitType.USER) {
            Long uid = BaseContext.getCurrentId();
            identity = uid != null ? "u:" + uid : "ip:" + IpUtil.getIp();
        } else {
            identity = "ip:" + IpUtil.getIp();
        }

        String baseKey = StringUtils.isNotBlank(rateLimit.key())
                ? rateLimit.key()
                : pjp.getSignature().toShortString();
        String key = "rate_limit:" + baseKey + ":" + identity;

        try {
            Long count = stringRedisTemplate.opsForValue().increment(key);
            if (count != null && count == 1) {
                stringRedisTemplate.expire(key, rateLimit.window(), TimeUnit.SECONDS);
            }
            if (count != null && count > rateLimit.limit()) {
                log.warn("触发限流：key={}, count={}, limit={}", key, count, rateLimit.limit());
                throw new RateLimitException("请求过于频繁，请稍后再试");
            }
        } catch (RateLimitException e) {
            throw e;
        } catch (Exception e) {
            // Redis 不可用时降级放行，避免影响正常业务
            log.warn("限流检查失败，降级放行：{}", e.getMessage());
        }

        return pjp.proceed();
    }
}