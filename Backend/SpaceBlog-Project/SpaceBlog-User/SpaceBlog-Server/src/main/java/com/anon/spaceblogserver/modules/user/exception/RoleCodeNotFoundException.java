package com.anon.spaceblogserver.modules.user.exception;

import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.BaseException;

public class RoleCodeNotFoundException extends BaseException {
    public RoleCodeNotFoundException() {
        super();
    }

    public RoleCodeNotFoundException(String message) {
        super(HttpStatus.ERROR, message);
    }

    public RoleCodeNotFoundException(int code, String message) {
        super(code, message);
    }

    public RoleCodeNotFoundException(String message, Throwable cause) {
        super(HttpStatus.ERROR, message, cause);
    }
}
