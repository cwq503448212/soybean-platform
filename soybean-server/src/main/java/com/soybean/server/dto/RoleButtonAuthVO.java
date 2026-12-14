package com.soybean.server.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 角色按钮授权信息
 */
@Data
public class RoleButtonAuthVO {

    private List<Long> buttonIds = new ArrayList<>();
}
