package com.soybean.server.controller;

import com.soybean.server.common.ApiResponse;
import com.soybean.server.common.UserContext;
import com.soybean.server.dto.LoginRequest;
import com.soybean.server.dto.LoginTokenVO;
import com.soybean.server.dto.RefreshTokenRequest;
import com.soybean.server.dto.UserInfoVO;
import com.soybean.server.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录认证接口，路径与前端 src/service/api/auth.ts 对应
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<LoginTokenVO> login(@RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @GetMapping("/getUserInfo")
    public ApiResponse<UserInfoVO> getUserInfo() {
        return ApiResponse.ok(authService.getUserInfo(UserContext.getUserId()));
    }

    @PostMapping("/refreshToken")
    public ApiResponse<LoginTokenVO> refreshToken(@RequestBody RefreshTokenRequest request) {
        return ApiResponse.ok(authService.refreshToken(request));
    }
}
