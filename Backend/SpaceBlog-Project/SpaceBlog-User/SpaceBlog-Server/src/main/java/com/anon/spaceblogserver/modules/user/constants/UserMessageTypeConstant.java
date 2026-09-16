package com.anon.spaceblogserver.modules.user.constants;

public class UserMessageTypeConstant {

    /**
     * 回复消息
     * 当用户收到其他用户的回复消息时，如评论回复，文章回复时，会使用此类型
     */
    public static final String REPLY = "reply";

    /**
     * 普通消息
     * 可用于不需要专门分类的消息
     */
    public static final String NORMAL = "normal";
}
