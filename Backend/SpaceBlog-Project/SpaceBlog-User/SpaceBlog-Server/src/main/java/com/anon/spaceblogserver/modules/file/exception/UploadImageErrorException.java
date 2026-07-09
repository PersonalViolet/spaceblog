package com.anon.spaceblogserver.modules.file.exception;

import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.BaseException;

public class UploadImageErrorException extends BaseException {
    public UploadImageErrorException() {
        super();
    }

    public UploadImageErrorException(String message) {
        super(HttpStatus.ERROR, message);
    }

    public UploadImageErrorException(int code, String message) {
        super(code, message);
    }

    public UploadImageErrorException(String message, Throwable cause) {
        super(HttpStatus.ERROR, message, cause);
    }
}
