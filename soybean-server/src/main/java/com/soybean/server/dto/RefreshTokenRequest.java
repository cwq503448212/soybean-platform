package com.soybean.server.dto;

import lombok.Data;

/**
 * 刷新 token 请求，对应前端请求体 { refreshToken }
 */
@Data
public class RefreshTokenRequest {

    private String refreshToken;
}
