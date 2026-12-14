package com.soybean.server.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 角色菜单授权信息
 */
@Data
public class RoleMenuAuthVO {

    /** 角色登录后的首页路由名称 */
    private String home;

    private List<Long> menuIds = new ArrayList<>();
}
