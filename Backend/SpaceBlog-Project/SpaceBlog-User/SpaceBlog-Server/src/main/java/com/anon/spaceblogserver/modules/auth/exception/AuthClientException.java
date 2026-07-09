package com.anon.spaceblogserver.modules.auth.exception;

import com.anon.common.exception.ClientException;

public class AuthClientException extends ClientException {
    public AuthClientException() {
        super();
    }

    public AuthClientException(String message) {
        super(message);
    }

    public AuthClientException(int code, String message) {
        super(code,message);
    }

    public AuthClientException(int code, String message, Throwable cause) {
        super(code,message, cause);
    }

    public AuthClientException(String message, Throwable cause) {
        super(message, cause);
    }
}
