package com.soybean.server.common;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * token 中携带的负载信息
 */
@Data
@AllArgsConstructor
public class TokenPayload {

    private Long userId;

    private String userName;

    /** token 类型：access / refresh */
    private String type;
}
