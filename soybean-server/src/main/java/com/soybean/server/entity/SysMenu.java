package com.soybean.server.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import java.time.LocalDateTime;

/**
 * 系统菜单（同时作为前端动态路由的来源）
 */
@Entity
@Table(name = "sys_menu", uniqueConstraints = @UniqueConstraint(columnNames = "route_name"))
@Getter
@Setter
public class SysMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 父菜单 id，顶级菜单为 0 */
    @Column(name = "parent_id", nullable = false)
    private Long parentId = 0L;

    /** 菜单类型：1 目录、2 菜单 */
    @Column(name = "menu_type", length = 1)
    private String menuType;

    @Column(name = "menu_name", nullable = false, length = 100)
    private String menuName;

    /** 路由名称（唯一），前端路由 key */
    @Column(name = "route_name", nullable = false, length = 100)
    private String routeName;

    @Column(name = "route_path", nullable = false, length = 200)
    private String routePath;

    /** 组件，形如 layout.base$view.home */
    @Column(name = "component", length = 200)
    private String component;

    /** 重定向（JSON 字符串），仅目录/隐藏页使用 */
    @Column(name = "redirect_json", length = 500)
    private String redirectJson;

    /** 路由 props（JSON 字符串），如 iframe 页面的 url */
    @Column(name = "props_json", columnDefinition = "TEXT")
    private String propsJson;

    @Column(name = "icon", length = 100)
    private String icon;

    /** 图标类型：1 iconify、2 本地图标 */
    @Column(name = "icon_type", length = 1)
    private String iconType;

    @Column(name = "i18n_key", length = 100)
    private String i18nKey;

    /** 排序，order 是 SQL 关键字，列名使用 sort_order */
    @Column(name = "sort_order")
    private Integer order;

    /** 状态：1 启用、2 禁用 */
    @Column(name = "status", length = 1)
    private String status;

    /** 是否为常量路由（无需授权，如 403/404/500/login） */
    @Column(name = "constant_flag")
    private Boolean constant;

    @Column(name = "keep_alive")
    private Boolean keepAlive;

    @Column(name = "hide_in_menu")
    private Boolean hideInMenu;

    @Column(name = "active_menu", length = 100)
    private String activeMenu;

    @Column(name = "multi_tab")
    private Boolean multiTab;

    @Column(name = "fixed_index_in_tab")
    private Integer fixedIndexInTab;

    @Column(name = "href", length = 500)
    private String href;

    /** 路由 query（JSON 字符串，前端表单为 [{key,value}]） */
    @Column(name = "query_json", columnDefinition = "TEXT")
    private String queryJson;

    @Column(name = "create_by", length = 50)
    private String createBy;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_by", length = 50)
    private String updateBy;

    @Column(name = "update_time")
    private LocalDateTime updateTime;
}
