package com.soybean.server.config;

import com.soybean.server.dto.MenuButtonForm;
import lombok.Data;

import java.util.List;

/**
 * 菜单种子数据，由前端路由定义生成（src/main/resources/menu-seed.json）
 */
@Data
public class MenuSeed {

    /** 父级菜单的路由名称，顶级为 null */
    private String parentRouteName;

    private String menuType;

    private String menuName;

    private String routeName;

    private String routePath;

    private String component;

    private String redirectJson;

    private String propsJson;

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

    private String queryJson;

    /** 原始路由的 meta.roles，用于初始化角色授权 */
    private List<String> roles;

    private List<MenuButtonForm> buttons;
}
