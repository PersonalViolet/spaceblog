package com.anon.spaceblogserver.modules.user.constants;

/**
 * 用户消息相关的校验常量
 */
public class UserMessageValidationConstant {

    /**
     * 消息列表默认返回条数
     */
    public static final int DEFAULT_LIMIT = 10;

    /**
     * 消息列表单页最大返回条数
     */
    public static final int MAX_LIMIT = 50;

    /**
     * 单次批量标记已读的最大消息条数
     */
    public static final int MAX_READ_BATCH_SIZE = 200;

    /**
     * 未读消息类型统计中，未出现在数据库结果里的类型所使用的默认未读数
     */
    public static final long ZERO_UNREAD_COUNT = 0L;
}
