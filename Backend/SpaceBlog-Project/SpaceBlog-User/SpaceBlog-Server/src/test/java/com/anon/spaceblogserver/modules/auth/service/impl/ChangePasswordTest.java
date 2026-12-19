package com.anon.spaceblogserver.modules.auth.service.impl;

import com.anon.common.exception.ClientException;
import com.anon.spaceblogserver.modules.auth.POJO.ChangePasswordDTO;
import com.anon.spaceblogserver.modules.auth.mapper.AuthMapper;
import com.anon.spaceblogserver.modules.user.api.UserReadApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChangePasswordTest {
    @Mock UserReadApi userReadApi;
    @Mock AuthMapper authMapper;
    @Mock RedisTemplate<String, Object> redisTemplate;
    @Mock Cursor<String> cursor;
    @Spy BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
    @InjectMocks AuthServiceImpl service;

    private final MockHttpServletResponse response = new MockHttpServletResponse();
    private final String oldDigest = "a".repeat(64);
    private final String newDigest = "b".repeat(64);

    private void change(String next) {
        ChangePasswordDTO dto = new ChangePasswordDTO();
        dto.setOldPassword(oldDigest);
        dto.setNewPassword(next);
        service.changePassword(dto, response);
    }

    @Test
    void requiresLogin() {
        when(userReadApi.getCurrentUserId()).thenReturn(null);
        assertEquals(401, assertThrows(ClientException.class, () -> change(newDigest)).getCode());
        verifyNoInteractions(authMapper, redisTemplate);
    }

    @Test
    void rejectsInvalidOrUnchangedPassword() {
        when(userReadApi.getCurrentUserId()).thenReturn(7L);
        for (String next : new String[]{null, "bad", oldDigest}) {
            assertEquals(400, assertThrows(ClientException.class, () -> change(next)).getCode());
        }
        verifyNoInteractions(authMapper, redisTemplate);
    }

    @Test
    void rejectsWrongCurrentPassword() {
        when(userReadApi.getCurrentUserId()).thenReturn(7L);
        String previous = encoder.encode("wrong");
        when(authMapper.passwordForChange(7L)).thenReturn(previous);
        assertEquals(400, assertThrows(ClientException.class, () -> change(newDigest)).getCode());
        verify(authMapper, never()).replacePassword(anyLong(), anyString(), anyString());
        verifyNoInteractions(redisTemplate);
    }

    @Test
    void rejectsConcurrentChange() {
        when(userReadApi.getCurrentUserId()).thenReturn(7L);
        String previous = encoder.encode(oldDigest);
        when(authMapper.passwordForChange(7L)).thenReturn(previous);
        assertEquals(409, assertThrows(ClientException.class, () -> change(newDigest)).getCode());
        verifyNoInteractions(redisTemplate);
    }

    @Test
    void storesBcryptAndRevokesAllDevicesForCurrentAccount() {
        when(userReadApi.getCurrentUserId()).thenReturn(7L);
        String previous = encoder.encode(oldDigest);
        when(authMapper.passwordForChange(7L)).thenReturn(previous);
        when(authMapper.replacePassword(eq(7L), eq(previous), anyString())).thenReturn(1);
        when(redisTemplate.scan(any(ScanOptions.class))).thenReturn(cursor);
        List<String> sessions = List.of("user:login:7:one", "user:login:7:two");
        doCallRealMethod().when(cursor).forEachRemaining(any());
        when(cursor.hasNext()).thenReturn(true, true, false);
        when(cursor.next()).thenReturn(sessions.get(0), sessions.get(1));

        change(newDigest);

        verify(authMapper).replacePassword(eq(7L), eq(previous), argThat(hash -> encoder.matches(newDigest, hash)));
        verify(redisTemplate).scan(argThat(options -> "user:login:7:*".equals(options.getPattern())));
        verify(redisTemplate).delete(sessions);
        assertEquals(0, response.getCookies()[0].getMaxAge());
    }
}
