package com.soybean.server.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色列表行数据，对应前端 Api.SystemManage.Role
 */
@Data
public class RoleVO {

    private Long id;

    private String roleName;

    private String roleCode;

    private String roleDesc;

    /** 1 启用、2 禁用 */
    private String status;

    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    private String updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
