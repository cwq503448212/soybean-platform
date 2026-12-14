package com.soybean.server.dto;

import lombok.Data;

/**
 * 登录请求，对应前端请求体 { userName, password }
 */
@Data
public class LoginRequest {

    private String userName;

    private String password;
}
