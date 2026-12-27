package com.sky.aspect;

import com.alibaba.fastjson.JSON;
import com.sky.annotation.OperationLog;
import com.sky.context.BaseContext;
import com.sky.mapper.OperationLogMapper;
import com.sky.utils.IpUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志切面
 */
@Aspect
@Component
@Slf4j
@Order(2)
public class OperationLogAspect {

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint pjp, OperationLog operationLog) throws Throwable {
        long start = System.currentTimeMillis();

        com.sky.entity.OperationLog entity = new com.sky.entity.OperationLog();
        entity.setModule(operationLog.module());
        entity.setOperation(operationLog.operation());
        entity.setMethod(pjp.getSignature().toShortString());
        entity.setOperatorId(BaseContext.getCurrentId());
        entity.setIp(IpUtil.getIp());
        entity.setCreateTime(LocalDateTime.now());
        try {
            entity.setParams(buildParams(pjp.getArgs()));
        } catch (Exception e) {
            entity.setParams("参数序列化失败");
        }

        try {
            Object result = pjp.proceed();
            entity.setSuccess(1);
            return result;
        } catch (Throwable e) {
            entity.setSuccess(0);
            String msg = e.getMessage();
            entity.setErrorMsg(msg != null && msg.length() > 500 ? msg.substring(0, 500) : msg);
            throw e;
        } finally {
            entity.setCostMs(System.currentTimeMillis() - start);
            try {
                operationLogMapper.insert(entity);
            } catch (Exception e) {
                log.error("操作日志保存失败", e);
            }
        }
    }

    /**
     * 序列化参数：过滤不可序列化对象，密码脱敏，超长截断
     */
    private String buildParams(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        List<Object> list = new ArrayList<>();
        for (Object arg : args) {
            if (arg instanceof MultipartFile
                    || arg instanceof HttpServletRequest
                    || arg instanceof HttpServletResponse) {
                continue;
            }
            list.add(arg);
        }
        String json = JSON.toJSONString(list);
        // 密码脱敏
        json = json.replaceAll("(\"password\"\\s*:\\s*\")[^\"]*(\")", "$1******$2");
        if (json.length() > 2000) {
            json = json.substring(0, 2000) + "...";
        }
        return json;
    }
}