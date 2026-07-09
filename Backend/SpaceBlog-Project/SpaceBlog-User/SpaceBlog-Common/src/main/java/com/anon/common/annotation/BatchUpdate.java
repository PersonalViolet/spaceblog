package com.anon.common.annotation;

import com.anon.common.constant.MySQLBatchSizeConstants;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记需要批量更新的方法
 * 被注解的方法返回值类型应为 int，表示受影响的行数
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface BatchUpdate {
    /**
     * 批次大小，默认值为 100
     */
    int batchSize() default MySQLBatchSizeConstants.DEFAULT_UPDATE_BATCH_SIZE;

    /**
     * 是否启用日志输出
     */
    boolean enableLog() default true;
}
