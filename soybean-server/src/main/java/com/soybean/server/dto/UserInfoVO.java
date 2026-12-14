package com.soybean.server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 用户信息，对应前端 Api.Auth.UserInfo
 */
@Data
@AllArgsConstructor
public class UserInfoVO {

    /** 用户 id，前端按字符串使用 */
    private String userId;

    private String userName;

    /** 角色编码集合，如 R_SUPER */
    private List<String> roles;

    /** 按钮权限编码集合 */
    private List<String> buttons;
}
