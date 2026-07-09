package com.anon.spaceblogserver.modules.auth.exception;

import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.BaseException;

public class RegisterErrorException extends BaseException {
    public RegisterErrorException() {
        super();
    }

    public RegisterErrorException(String message) {
        super(HttpStatus.ERROR, message);
    }

    public RegisterErrorException(int code, String message) {
        super(code, message);
    }

    public RegisterErrorException(String message, Throwable cause) {
        super(HttpStatus.ERROR, message, cause);
    }
}
