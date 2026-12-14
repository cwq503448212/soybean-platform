package com.soybean.server.dto;

import lombok.Data;

import java.util.List;

/**
 * 保存角色菜单授权
 */
@Data
public class RoleMenuAuthForm {

    private Long roleId;

    private String home;

    private List<Long> menuIds;
}
