package com.anon.spaceblogserver.modules.user.service.impl;

import com.anon.spaceblogserver.modules.user.POJO.entity.Message;
import com.anon.spaceblogserver.modules.user.mapper.UserMessageMapper;
import com.anon.spaceblogserver.modules.user.service.UserMessageService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserMessageServiceImplTest {

    @MockitoBean
    private UserMessageMapper userMessageMapper;

    @Autowired
    private UserMessageService userMessageService;

    @Test
    void sendMessage() {
        Message successMessage = Message.builder()
                .userId(1L)
                .senderId(2L)
                .messageType("text")
                .targetId(3L)
                .targetType("user")
                .title("测试消息11")
                .content("这是一条测试消息")
                .extra("{}")
                .build();
        Mockito.when(userMessageMapper.insert(successMessage)).thenReturn(1);
        Boolean result = userMessageService.sendMessage(successMessage);
        assertTrue(result);
        Message failMessage = Message.builder()
                .userId(1L)
                .senderId(2L)
                .messageType("text")
                .targetId(3L)
                .targetType("user")
                .title("测试消息11")
                .content("这是一条测试消息")
                .extra("{}")
                .build();
        Mockito.when(userMessageMapper.insert(failMessage)).thenReturn(0);
        result = userMessageService.sendMessage(failMessage);
        assertFalse(result);
    }
}