package com.soybean.server.dto;

import lombok.Data;

/**
 * 角色新增/编辑表单
 */
@Data
public class RoleForm {

    private String roleName;

    private String roleCode;

    private String roleDesc;

    /** 1 启用、2 禁用 */
    private String status;
}
