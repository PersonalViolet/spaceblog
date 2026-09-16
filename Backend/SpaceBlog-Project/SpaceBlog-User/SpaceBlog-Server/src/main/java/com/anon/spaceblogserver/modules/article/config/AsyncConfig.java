package com.anon.spaceblogserver.modules.article.config;

import com.alibaba.fastjson.JSON;
import com.anon.common.POJO.DTO.ArticleMarkdownDraftDTO;
import com.anon.spaceblogserver.modules.user.POJO.entity.Message;
import com.anon.spaceblogserver.modules.user.api.UserWriteApi;
import com.anon.spaceblogserver.modules.user.constants.UserMessageSenderIdConstant;
import com.anon.spaceblogserver.modules.user.constants.UserMessageTypeConstant;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.lang.reflect.Method;
import java.util.concurrent.Executor;

@Configuration
@Slf4j
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    @Autowired
    private UserWriteApi userWriteApi;

    /**
     * 配置异步任务执行器
     * 用于专门处理保存文章异步任务的异步任务执行器
     * @return 异步任务执行器
     */
    @NotNull
    @Override
    @Bean(name = "articleExecutor")
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5); // 核心线程数
        executor.setMaxPoolSize(10); // 最大线程数
        executor.setQueueCapacity(25); // 队列容量
        executor.setThreadNamePrefix("ArticleAsyncExecutorThread-"); // 线程名称前缀
        executor.initialize();
        return executor;
    }

    @NotNull
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return new AsyncExceptionHandler();
    }

    class AsyncExceptionHandler implements AsyncUncaughtExceptionHandler {

        @Override
        public void handleUncaughtException(@NotNull Throwable ex, Method method, @NotNull Object... params) {
            log.error("AsyncError: {}, Method: {}, Param: {}",
                    ex.getMessage(), method.getName(),
                    JSON.toJSONString(params), ex);
            ArticleMarkdownDraftDTO dto = (ArticleMarkdownDraftDTO) params[0];
            String title = dto.getTitle();
            String content = String.format("你想要发布的文章《%s》保存失败，请稍后重试", title);
            Long userId = (Long) params[2];
            Message message = Message.builder().userId(userId)
                    .senderId(UserMessageSenderIdConstant.SYSTEM_SENDER_ID)
                    .title("文章保存失败")
                    .content(content)
                    .messageType(UserMessageTypeConstant.NORMAL)
                    .build();
            Boolean isSuccess = userWriteApi.sendMessage(message);
            if (!isSuccess) {
                log.error("发送消息失败，用户ID: {}, 消息内容: {}", userId, content);
            }
        }
    }
}
