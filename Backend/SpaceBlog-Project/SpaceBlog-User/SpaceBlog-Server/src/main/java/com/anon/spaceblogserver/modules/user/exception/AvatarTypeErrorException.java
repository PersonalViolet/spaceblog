package com.anon.spaceblogserver.modules.user.exception;

import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.BaseException;

public class AvatarTypeErrorException extends BaseException {
    public AvatarTypeErrorException() {
        super();
    }

    public AvatarTypeErrorException(String message) {
        super(HttpStatus.ERROR, message);
    }

    public AvatarTypeErrorException(int code, String message) {
        super(code, message);
    }

    public AvatarTypeErrorException(String message, Throwable cause) {
        super(HttpStatus.ERROR, message, cause);
    }

}
