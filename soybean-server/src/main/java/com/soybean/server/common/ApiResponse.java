package com.soybean.server.common;

import lombok.Getter;

/**
 * 统一响应体，结构与前端约定保持一致：{ code, msg, data }
 */
@Getter
public class ApiResponse<T> {

    private final String code;

    private final String msg;

    private final T data;

    private ApiResponse(String code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(ResultCode.SUCCESS, "ok", data);
    }

    public static <T> ApiResponse<T> ok() {
        return new ApiResponse<>(ResultCode.SUCCESS, "ok", null);
    }

    public static <T> ApiResponse<T> fail(String code, String msg) {
        return new ApiResponse<>(code, msg, null);
    }
}
