package com.anon.spaceblogserver.modules.user.exception;

import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.BaseException;

public class UserNotLoginException extends BaseException {
    public UserNotLoginException() {
        super();
    }

    public UserNotLoginException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }

    public UserNotLoginException(int code, String message) {
        super(code, message);
    }

    public UserNotLoginException(String message, Throwable cause) {
        super(HttpStatus.UNAUTHORIZED, message, cause);
    }
}
