package com.anon.common.exception;

public class ServerException extends BaseException{

    public ServerException() {
        super();
    }

    public ServerException(String message) {
        super(message);
    }

    public ServerException(int code, String message) {
        super(code,message);
    }

    public ServerException(int code, String message, Throwable cause) {
        super(code,message, cause);
    }

    public ServerException(String message, Throwable cause) {
        super(message, cause);
    }

}
