package com.anon.common.aspect;

import com.anon.common.annotation.BatchUpdate;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Aspect
@Component
public class BatchUpdateAspect {

    /**
     * 拦截带有 @BatchUpdate 注解的方法
     */
    @Around("@annotation(batchUpdate)")
    public Object handleBatchUpdate(ProceedingJoinPoint joinPoint, BatchUpdate batchUpdate) throws Throwable {
        // 获取方法参数
        Object[] args = joinPoint.getArgs();
        if (args.length == 0) {
            throw new IllegalArgumentException("被 @BatchUpdate 标记的方法至少需要一个参数");
        }

        Object data = args[0];
        int batchSize = batchUpdate.batchSize();
        boolean enableLog = batchUpdate.enableLog();

        // 根据参数类型分批处理
        if (data instanceof List) {
            return processList((List<?>) data, joinPoint, args, batchSize, enableLog);
        } else if (data instanceof Set) {
            return processSet((Set<?>) data, joinPoint, args, batchSize, enableLog);
        } else if (data instanceof Map) {
            return processMap((Map<?, ?>) data, joinPoint, args, batchSize, enableLog);
        } else {
            throw new IllegalArgumentException("被 @BatchUpdate 标记的方法第一个参数必须是 List、Set 或 Map 类型");
        }
    }

    /**
     * 处理 List 类型数据
     */
    private Object processList(List<?> dataList, ProceedingJoinPoint joinPoint, Object[] args, int batchSize, boolean enableLog) throws Throwable {
        int totalProcessed = 0;
        for (int i = 0; i < dataList.size(); i += batchSize) {
            List<?> batch = dataList.subList(i, Math.min(i + batchSize, dataList.size()));
            args[0] = batch;
            Object result = joinPoint.proceed(args);
            totalProcessed += getResultCount(result);
            if (enableLog) {
                log.info("当前批次处理数量: {}, 累计处理数量: {}", batch.size(), totalProcessed);
            }
        }
        return totalProcessed;
    }

    /**
     * 处理 Set 类型数据
     */
    private Object processSet(Set<?> dataSet, ProceedingJoinPoint joinPoint, Object[] args, int batchSize, boolean enableLog) throws Throwable {
        List<?> dataList = new ArrayList<>(dataSet); // 转换为 List 以便分批
        return processList(dataList, joinPoint, args, batchSize, enableLog);
    }

    /**
     * 处理 Map 类型数据
     */
    private Object processMap(Map<?, ?> dataMap, ProceedingJoinPoint joinPoint, Object[] args, int batchSize, boolean enableLog) throws Throwable {
        List<Map.Entry<?, ?>> entryList = new ArrayList<>(dataMap.entrySet()); // 转换为 Entry 列表
        int totalProcessed = 0;
        for (int i = 0; i < entryList.size(); i += batchSize) {
            List<Map.Entry<?, ?>> batch = entryList.subList(i, Math.min(i + batchSize, entryList.size()));
            Map<Object, Object> batchMap = new HashMap<>();
            for (Map.Entry<?, ?> entry : batch) {
                batchMap.put(entry.getKey(), entry.getValue());
            }
            args[0] = batchMap;
            Object result = joinPoint.proceed(args);
            totalProcessed += getResultCount(result);
            if (enableLog) {
                log.info("当前批次处理数量: {}, 累计处理数量: {}", batch.size(), totalProcessed);
            }
        }
        return totalProcessed;
    }

    /**
     * 获取方法返回值中的处理数量
     */
    private int getResultCount(Object result) {
        if (result instanceof Integer) {
            return (Integer) result;
        }
        return 0; // 默认返回 0
    }
}
