package com.anon.spaceblogserver.modules.article.constants;

public final class RabbitMQConstant {


    /**
     * 文章CRUD业务相关的交换机
     */
    public static final String ARTICLE_EVNENT_EXCHANGE_KEY = "spaceblog-article-event-exchange";

    /**
     * 文章保存到DB后相关队列
     */
    public static final String ARTICLE_SAVE_QUEUE_KEY = "spaceblog.article.save.queue";

    /**
     * 文章保存到DB后相关路由键
     */
    public static final String ARITLCE_SAVE_ROUTING_KEY = "spaceblog.article.save";


    /**
     * 其他模块的交换机、队列、路由键等常量
     * 此处暂未用到，仅供参考
     */
    public static final String OTHER_QUEUE_KEY = "spaceblog.other.queue";
    public static final String OTHER_ROUTING_KEY = "spaceblog.other";
    public static final String OTHER_EXCHANGE_KEY = "spaceblog-other-exchange";
}
