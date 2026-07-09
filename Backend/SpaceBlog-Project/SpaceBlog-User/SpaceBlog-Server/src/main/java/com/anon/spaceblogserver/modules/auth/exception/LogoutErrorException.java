package com.anon.spaceblogserver.modules.auth.exception;

import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.BaseException;

public class LogoutErrorException extends BaseException {
    public LogoutErrorException() {
        super();
    }

    public LogoutErrorException(String message) {
        super(HttpStatus.ERROR, message);  // 2001为权限相关错误状态码
    }

    public LogoutErrorException(int code, String message) {
        super(code, message);
    }

    public LogoutErrorException(String message, Throwable cause) {
        super(HttpStatus.ERROR, message, cause);
    }
}
