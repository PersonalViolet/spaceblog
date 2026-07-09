package com.anon.common.exception;

public class ClientException extends BaseException{

    public ClientException() {
        super();
    }

    public ClientException(String message) {
        super(message);
    }

    public ClientException(int code, String message) {
        super(code,message);
    }

    public ClientException(int code, String message, Throwable cause) {
        super(code,message, cause);
    }

    public ClientException(String message, Throwable cause) {
        super(message, cause);
    }
}
