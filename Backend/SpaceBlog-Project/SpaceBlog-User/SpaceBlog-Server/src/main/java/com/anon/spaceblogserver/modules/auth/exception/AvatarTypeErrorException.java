package com.anon.spaceblogserver.modules.auth.exception;

import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.BaseException;

public class AvatarTypeErrorException extends BaseException {
    public AvatarTypeErrorException() {
        super();
    }

    public AvatarTypeErrorException(String message) {
        super(HttpStatus.BAD_REQUEST, message);  // 2001为权限相关错误状态码
    }

    public AvatarTypeErrorException(int code, String message) {
        super(code, message);
    }

    public AvatarTypeErrorException(String message, Throwable cause) {
        super(HttpStatus.BAD_REQUEST, message, cause);
    }
}
