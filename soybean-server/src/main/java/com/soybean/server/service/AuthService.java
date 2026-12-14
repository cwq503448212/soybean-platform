package com.soybean.server.service;

import com.soybean.server.common.BusinessException;
import com.soybean.server.common.PasswordUtil;
import com.soybean.server.common.ResultCode;
import com.soybean.server.common.TokenException;
import com.soybean.server.common.TokenPayload;
import com.soybean.server.common.TokenUtil;
import com.soybean.server.dto.LoginRequest;
import com.soybean.server.dto.LoginTokenVO;
import com.soybean.server.dto.RefreshTokenRequest;
import com.soybean.server.dto.UserInfoVO;
import com.soybean.server.entity.SysRole;
import com.soybean.server.entity.SysUser;
import com.soybean.server.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 登录认证
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserRepository userRepository;

    private final TokenUtil tokenUtil;

    private final MenuService menuService;

    public LoginTokenVO login(LoginRequest request) {
        if (request == null || !StringUtils.hasText(request.getUserName()) || !StringUtils.hasText(request.getPassword())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "用户名和密码不能为空");
        }

        SysUser user = userRepository.findByUserName(request.getUserName().trim())
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));

        if (!PasswordUtil.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        if (!UserService.STATUS_ENABLED.equals(user.getStatus())) {
            throw new BusinessException("该账号已被禁用，请联系管理员");
        }

        return issueToken(user);
    }

    @Transactional(readOnly = true)
    public UserInfoVO getUserInfo(Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.TOKEN_INVALID, "登录状态无效，请重新登录");
        }

        SysUser user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResultCode.TOKEN_INVALID, "用户不存在或已被删除"));

        List<String> roles = user.getRoles().stream()
                .map(SysRole::getRoleCode)
                .sorted()
                .collect(Collectors.toList());

        // 按钮权限：由角色的按钮授权决定，前端 v-auth 使用
        return new UserInfoVO(String.valueOf(user.getId()), user.getUserName(), roles,
                menuService.userButtonCodes(user));
    }

    public LoginTokenVO refreshToken(RefreshTokenRequest request) {
        String refreshToken = request == null ? null : request.getRefreshToken();

        TokenPayload payload;
        try {
            payload = tokenUtil.parseRefreshToken(refreshToken);
        } catch (TokenException e) {
            // 刷新令牌失效时返回登出码，避免前端陷入刷新死循环
            throw new BusinessException(ResultCode.TOKEN_INVALID, "登录状态已失效，请重新登录");
        }

        SysUser user = userRepository.findById(payload.getUserId())
                .orElseThrow(() -> new BusinessException(ResultCode.TOKEN_INVALID, "登录状态已失效，请重新登录"));

        if (!UserService.STATUS_ENABLED.equals(user.getStatus())) {
            throw new BusinessException(ResultCode.TOKEN_INVALID, "该账号已被禁用，请联系管理员");
        }

        return issueToken(user);
    }

    private LoginTokenVO issueToken(SysUser user) {
        LoginTokenVO token = new LoginTokenVO();
        token.setToken(tokenUtil.createAccessToken(user.getId(), user.getUserName()));
        token.setRefreshToken(tokenUtil.createRefreshToken(user.getId(), user.getUserName()));

        return token;
    }
}
