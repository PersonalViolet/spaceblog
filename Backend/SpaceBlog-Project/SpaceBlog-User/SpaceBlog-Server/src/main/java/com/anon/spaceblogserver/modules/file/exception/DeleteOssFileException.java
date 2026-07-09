package com.anon.spaceblogserver.modules.file.exception;

import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.BaseException;

public class DeleteOssFileException extends BaseException {
    public DeleteOssFileException() {
        super();
    }

    public DeleteOssFileException(String message) {
        super(HttpStatus.ERROR, message);
    }

    public DeleteOssFileException(int code, String message) {
        super(code, message);
    }

    public DeleteOssFileException(String message, Throwable cause) {
        super(HttpStatus.ERROR, message, cause);
    }

}
