package com.anon.spaceblogserver.modules.file.exception;

import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.BaseException;

public class ExtractObjectKeyErrorException extends BaseException {
    public ExtractObjectKeyErrorException() {
        super();
    }

    public ExtractObjectKeyErrorException(String message) {
        super(HttpStatus.ERROR, message);
    }

    public ExtractObjectKeyErrorException(int code, String message) {
        super(code, message);
    }

    public ExtractObjectKeyErrorException(String message, Throwable cause) {
        super(HttpStatus.ERROR, message, cause);
    }
}
