package com.soybean.server.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜单列表项，对应前端 Api.SystemManage.Menu
 */
@Data
public class MenuVO {

    private Long id;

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

    private Object query;

    private List<MenuButtonVO> buttons;

    private String createBy;

    private LocalDateTime createTime;

    private String updateBy;

    private LocalDateTime updateTime;
}
