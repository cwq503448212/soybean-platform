package com.soybean.server.dto;

import lombok.Data;

import java.util.List;

/**
 * 菜单新增/编辑表单，字段与前端 menu-operate-modal 提交的参数一致
 */
@Data
public class MenuForm {

    private Long parentId;

    private String menuType;

    private String menuName;

    private String routeName;

    private String routePath;

    private String component;

    private String icon;

    private String iconType;

    private String i18nKey;

    private Integer order;

    private String status;

    private Boolean constant;

    private Boolean keepAlive;

    private Boolean hideInMenu;

    private String activeMenu;

    private Boolean multiTab;

    private Integer fixedIndexInTab;

    private String href;

    /** 前端为 [{key,value}] 数组 */
    private Object query;

    private List<MenuButtonForm> buttons;
}
