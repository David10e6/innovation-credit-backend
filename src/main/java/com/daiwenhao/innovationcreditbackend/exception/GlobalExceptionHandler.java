package com.daiwenhao.innovationcreditbackend.exception;

import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseVO> handleException(Exception e) {
        ResponseVO response = ResponseVO.serverError("服务器内部异常: " + e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ResponseVO> handleBusinessException(BusinessException e) {
        ResponseVO response = ResponseVO.error(e.getCode(), e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ResponseVO> handleValidationException(ValidationException e) {
        ResponseVO response = ResponseVO.error("数据校验失败: " + e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
}
