package com.anon.spaceblogserver.modules.auth.exception;

import com.anon.common.exception.ServerException;

public class AuthServerException extends ServerException {
    public AuthServerException() {
        super();
    }

    public AuthServerException(String message) {
        super(message);
    }

    public AuthServerException(int code, String message) {
        super(code,message);
    }

    public AuthServerException(int code, String message, Throwable cause) {
        super(code,message, cause);
    }

    public AuthServerException(String message, Throwable cause) {
        super(message, cause);
    }
}
