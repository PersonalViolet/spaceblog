package com.anon.framework.config.mqconfig;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ配置类
 * 因为该项目目前是单体架构，故在Framework模块中配置RabbitMQ相关的Bean，供Server模块调用。
 * 如果未来拆分成微服务架构，可以将RabbitMQ相关的配置类移动到Server模块中，或者根据需要拆分成多个配置类。
 */
// RabbitMQ 临时禁用（保留代码，以后可能启用）
@Slf4j
// @Configuration
public class RabbitConfig {
    /**
     * 使用json序列化机制，进行消息转换
     * @return
     */
    // @Bean
    public MessageConverter messageConverter(){
        return new Jackson2JsonMessageConverter();
    }


    // @Bean
    public RabbitTemplate rabbitTemplateCustomizer(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate();
        rabbitTemplate.setConnectionFactory(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        //设置确认回调
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            log.info("ConfirmCallback  确认结果 (true 代表发送成功) : {}  消息唯一标识 : {} 失败原因：{}", ack, correlationData, cause);
        });

        //设置消息抵达队列的确认回调
        rabbitTemplate.setReturnsCallback((returned) -> {
            log.info("ReturnsCallback    returned : {}", returned);
        });

        return rabbitTemplate;
    }
    /**
     * 定制RabbitTemplate
     * 1.服务器收到消息就回调
     *      1).spring.rabbitmq.publisher-confirms=true
     *      2).设置确认回调
     * 2.消息正确抵达队列进行回调
     *      1)spring.rabbitmq.publisher-returns=true
     *       spring.rabbitmq.template.mandatory=true
     *      2)设置消息抵达队列的确认回调
     *
     * 3.消费端确认(保证每个消息被正确消费，此时才可以让Broker删除这个消息)
     *          手动签收消息设置：
     *          spring.rabbitmq.listener.simple.acknowledge-mode=manual
     */
//    @PostConstruct
//    public void initRabbitTemplate() {
//
//        //设置确认回调
//        rabbitTemplate.setConfirmCallback(new RabbitTemplate.ConfirmCallback() {
//            /**
//             * ConfirmCallback机制只确认消息是否到达exchange(交换器)，不保证消息可以路由到正确的queue;
//             * 需要设置：publisher-confirm-type: CORRELATED；
//             * springboot版本较低 参数设置改成：publisher-confirms: true
//             *
//             * @param correlationData 当前消息的唯一关联数据（这个是消息的唯一Id）
//             * @param ack             消息是否成功收到
//             * @param cause           失败的原因
//             */
//            @Override
//            public void confirm(CorrelationData correlationData, boolean ack, String cause) {
//                log.info("ConfirmCallback  确认结果 (true代表发送成功) : {}  消息唯一标识 : {} 失败原因 ：{}",ack,correlationData,cause);
//            }
//        });
//
//
//        //设置消息抵达队列的确认回调
//        rabbitTemplate.setReturnsCallback(new RabbitTemplate.ReturnsCallback() {
//
//            /**
//             * 只要消息没有投递给指定的队列，就触发这个失败回调
//             * @param message   投递失败的消息详细信息
//             * @param replyCode 回复的状态码
//             * @param replyText 回复的文本内容
//             * @param exchange  当时这个消息发给哪个交换机
//             * @param routingKey 当时这个消息用哪个路由键
//             */
//            @Override
//            public void returnedMessage(ReturnedMessage returned) {
////                实现接口ReturnCallback，重写 returnedMessage() 方法，
////                方法有五个参数
////                message（消息体）、
////                replyCode（响应code）、
////                replyText（响应内容）、
////                exchange（交换机）、
////                routingKey（队列）。
//                log.info("ReturnsCallback    returned : {}",returned);
//            }
//        });
//    }

}
