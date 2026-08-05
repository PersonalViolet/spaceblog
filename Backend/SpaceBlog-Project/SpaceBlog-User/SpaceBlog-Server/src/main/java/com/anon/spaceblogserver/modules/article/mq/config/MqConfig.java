package com.anon.spaceblogserver.modules.article.mq.config;

import com.anon.spaceblogserver.modules.article.constants.RabbitMQConstant;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// RabbitMQ 临时禁用（保留代码，以后可能启用）
// @Configuration
public class MqConfig {

    // @Bean
    public Queue articleSaveQueue() {
        return new Queue(RabbitMQConstant.ARTICLE_SAVE_QUEUE_KEY, true, false, false);
    }

    // @Bean
    public Exchange articleEventExchange() {
        return new TopicExchange(RabbitMQConstant.ARTICLE_EVNENT_EXCHANGE_KEY, true, false);
    }

    // @Bean
    public Binding articleSaveBinding() {
        return BindingBuilder.bind(articleSaveQueue())
                .to(articleEventExchange())
                .with(RabbitMQConstant.ARITLCE_SAVE_ROUTING_KEY)
                .noargs();
    }
}
