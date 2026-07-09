package com.anon.spaceblogserver.exceptionHandler;


import com.anon.common.core.domain.AjaxResult;
import com.anon.common.exception.BaseException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理请求体参数验证异常 (@Validated on @RequestBody)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<AjaxResult> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        BindingResult bindingResult = e.getBindingResult();
        String errorMessage = getFirstErrorMessage(bindingResult);

        log.warn("参数验证失败: {}", errorMessage);
        AjaxResult Result = AjaxResult.error(HttpStatus.BAD_REQUEST.value(), errorMessage);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Result);
    }

    /**
     * 处理查询参数/表单参数验证异常 (@Validated on @RequestParam, etc.)
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<AjaxResult> handleBindException(BindException e) {
        BindingResult bindingResult = e.getBindingResult();
        String errorMessage = getFirstErrorMessage(bindingResult);

        log.warn("参数绑定验证失败: {}", errorMessage);
        AjaxResult result =  AjaxResult.error(HttpStatus.BAD_REQUEST.value(), errorMessage);
        return  ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
    }

    /**
     * 获取第一个验证错误信息
     */
    private String getFirstErrorMessage(BindingResult bindingResult) {
        List<FieldError> fieldErrors = bindingResult.getFieldErrors();
        if (!fieldErrors.isEmpty()) {
            FieldError firstError = fieldErrors.get(0);
            return firstError.getDefaultMessage();
        }
        return "参数验证失败";
    }

    /**
     * 处理业务异常 (BaseException 及其子类)
     */
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<AjaxResult> handleBaseException(BaseException e) {
        log.warn("业务异常: {}", e.getMessage());
        // 确保状态码是有效的 HTTP 状态码
        int statusCode = e.getCode();
        if (statusCode <= 0 || statusCode > 999) {
            // 如果异常代码无效，默认使用 500 内部服务器错误
            statusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
        }
        AjaxResult result = AjaxResult.error(statusCode, e.getMessage());
        return ResponseEntity.status(statusCode).body(result);
    }
}
