package com.soybean.server.dto;

import lombok.Data;

/**
 * 角色列表查询参数，对应前端 Api.SystemManage.RoleSearchParams
 */
@Data
public class RoleQuery {

    private long current = 1;

    private long size = 10;

    private String roleName;

    private String roleCode;

    private String status;
}
