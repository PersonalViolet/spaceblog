package com.anon.spaceblogserver.modules.tag.mq.consumer;

import com.anon.common.event.BaseEvent;
import com.anon.spaceblogserver.modules.article.mq.message.ArticleCreateData;
import com.anon.spaceblogserver.modules.tag.constants.RabbitMQConstant;
import com.anon.spaceblogserver.modules.tag.constants.TagTargetTypeConstant;
import com.anon.spaceblogserver.modules.tag.service.TagService;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
// RabbitMQ 临时禁用（保留代码，以后可能启用）
// @RabbitListener(queues = {RabbitMQConstant.ARTICLE_SAVE_QUEUE_KEY})
public class ArticleCreateConsumer {
    @Autowired
    private TagService tagService;

//    @RabbitHandler
//    public void listener(BaseEvent<ArticleCreateData> baseEvent, Channel channel, Message message) throws IOException {
//        ArticleCreateData data = baseEvent.getData();
//        Long articleId = data.getArticleId();
//    }
}
