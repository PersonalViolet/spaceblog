package com.anon.spaceblogserver.modules.auth.exception;

import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.BaseException;

public class LoginErrorException extends BaseException {
    public LoginErrorException() {
        super();
    }

    public LoginErrorException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);  // 2001为权限相关错误状态码
    }

    public LoginErrorException(int code, String message) {
        super(code, message);
    }

    public LoginErrorException(String message, Throwable cause) {
        super(HttpStatus.UNAUTHORIZED, message, cause);
    }
}
