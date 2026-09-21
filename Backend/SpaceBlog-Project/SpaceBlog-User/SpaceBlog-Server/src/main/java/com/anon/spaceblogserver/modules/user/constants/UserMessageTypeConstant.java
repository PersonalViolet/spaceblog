package com.anon.spaceblogserver.modules.user.constants;

import java.util.List;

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

    /**
     * 全部消息类型
     * 注意：必须在上述类型常量之后声明，否则静态初始化时取到的是 null
     */
    public static final List<String> ALL_TYPES = List.of(NORMAL, REPLY);

    /**
     * 判断消息类型是否为已声明的合法类型
     *
     * @param messageType 待校验的消息类型
     * @return true-合法，false-非法或为空
     */
    public static boolean isValid(String messageType) {
        return messageType != null && ALL_TYPES.contains(messageType);
    }
}
