package com.soybean.server.common;

import lombok.Getter;

/**
 * token 解析异常
 */
@Getter
public class TokenException extends RuntimeException {

    /** true 表示签名有效但已过期，false 表示 token 非法 */
    private final boolean expired;

    public TokenException(boolean expired) {
        super(expired ? "token expired" : "token invalid");
        this.expired = expired;
    }
}
