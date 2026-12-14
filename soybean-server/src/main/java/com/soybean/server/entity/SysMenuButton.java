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
 * 菜单下的按钮权限
 */
@Entity
@Table(name = "sys_menu_button")
@Getter
@Setter
public class SysMenuButton {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "menu_id", nullable = false)
    private Long menuId;

    /** 按钮权限编码，如 user:add */
    @Column(name = "code", nullable = false, length = 100)
    private String code;

    /** 按钮描述，desc 是 SQL 关键字 */
    @Column(name = "descr", length = 100)
    private String desc;

    @Column(name = "create_by", length = 50)
    private String createBy;

    @Column(name = "create_time")
    private LocalDateTime createTime;
}
