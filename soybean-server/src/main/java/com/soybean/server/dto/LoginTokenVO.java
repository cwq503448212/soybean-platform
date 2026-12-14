package com.soybean.server.dto;

import lombok.Data;

/**
 * 登录返回的令牌，对应前端 Api.Auth.LoginToken
 */
@Data
public class LoginTokenVO {

    private String token;

    private String refreshToken;
}
