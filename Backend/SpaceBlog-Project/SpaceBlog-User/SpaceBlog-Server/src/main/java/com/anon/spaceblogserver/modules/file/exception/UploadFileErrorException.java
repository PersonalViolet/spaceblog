package com.anon.spaceblogserver.modules.file.exception;

import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.BaseException;

public class UploadFileErrorException extends BaseException {
    public UploadFileErrorException() {
        super();
    }

    public UploadFileErrorException(String message) {
        super(HttpStatus.ERROR, message);
    }

    public UploadFileErrorException(int code, String message) {
        super(code, message);
    }

    public UploadFileErrorException(String message, Throwable cause) {
        super(HttpStatus.ERROR, message, cause);
    }
}
