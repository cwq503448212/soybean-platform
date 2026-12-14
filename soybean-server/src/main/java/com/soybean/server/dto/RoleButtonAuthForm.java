package com.soybean.server.dto;

import lombok.Data;

import java.util.List;

/**
 * 保存角色按钮授权
 */
@Data
public class RoleButtonAuthForm {

    private Long roleId;

    private List<Long> buttonIds;
}
