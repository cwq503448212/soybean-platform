package com.soybean.server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 角色下拉选项，对应前端 Api.SystemManage.AllRole
 */
@Data
@AllArgsConstructor
public class RoleOptionVO {

    private Long id;

    private String roleName;

    private String roleCode;
}
