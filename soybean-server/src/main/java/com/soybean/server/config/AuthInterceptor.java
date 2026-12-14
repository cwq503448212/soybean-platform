package com.soybean.server.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.soybean.server.common.ApiResponse;
import com.soybean.server.common.ResultCode;
import com.soybean.server.common.TokenException;
import com.soybean.server.common.TokenPayload;
import com.soybean.server.common.TokenUtil;
import com.soybean.server.common.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 登录态校验拦截器
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private static final String BEARER_PREFIX = "Bearer ";

    private final TokenUtil tokenUtil;

    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        try {
            TokenPayload payload = tokenUtil.parseAccessToken(resolveToken(request));
            UserContext.set(payload.getUserId(), payload.getUserName());

            return true;
        } catch (TokenException e) {
            if (e.isExpired()) {
                write(response, ResultCode.TOKEN_EXPIRED, "登录状态已过期，请稍后重试");
            } else {
                write(response, ResultCode.TOKEN_INVALID, "登录状态无效，请重新登录");
            }

            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private String resolveToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization == null) {
            return null;
        }

        String value = authorization.trim();
        if (value.isEmpty() || "null".equalsIgnoreCase(value)) {
            return null;
        }

        return value.startsWith(BEARER_PREFIX) ? value.substring(BEARER_PREFIX.length()).trim() : value;
    }

    private void write(HttpServletResponse response, String code, String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.fail(code, msg)));
    }
}
