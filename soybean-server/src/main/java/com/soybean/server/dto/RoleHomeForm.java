package com.soybean.server.dto;

import lombok.Data;

/**
 * 修改角色首页
 */
@Data
public class RoleHomeForm {

    private Long roleId;

    private String home;
}
