package com.soybean.server.dto;

import lombok.Data;

/**
 * 菜单按钮，对应前端 Api.SystemManage.MenuButton
 */
@Data
public class MenuButtonVO {

    private String code;

    private String desc;
}
