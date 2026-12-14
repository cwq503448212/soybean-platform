package com.soybean.server.common;

import lombok.Getter;

/**
 * 业务异常，由 GlobalExceptionHandler 统一转换为 ApiResponse
 */
@Getter
public class BusinessException extends RuntimeException {

    private final String code;

    public BusinessException(String message) {
        this(ResultCode.BUSINESS_ERROR, message);
    }

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }
}
