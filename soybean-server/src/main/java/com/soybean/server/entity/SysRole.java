package com.soybean.server.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 系统角色
 */
@Entity
@Table(name = "sys_role")
@Getter
@Setter
public class SysRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "role_name", nullable = false, length = 50)
    private String roleName;

    /** 角色编码，前端通过它做路由/按钮鉴权，如 R_SUPER、R_ADMIN、R_USER */
    @Column(name = "role_code", nullable = false, unique = true, length = 50)
    private String roleCode;

    @Column(name = "role_desc", length = 255)
    private String roleDesc;

    /** 状态：1 启用、2 禁用 */
    @Column(name = "status", length = 1)
    private String status;

    /** 该角色登录后的首页路由名称，如 home、manage_user */
    @Column(name = "home_route", length = 100)
    private String homeRoute;

    @Column(name = "create_by", length = 50)
    private String createBy;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_by", length = 50)
    private String updateBy;

    @Column(name = "update_time")
    private LocalDateTime updateTime;
}
