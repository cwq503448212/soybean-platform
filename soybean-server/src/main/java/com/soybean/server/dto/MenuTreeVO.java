package com.soybean.server.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单树节点，对应前端 Api.SystemManage.MenuTree
 */
@Data
public class MenuTreeVO {

    private Long id;

    private String label;

    /** 国际化 key，前端用它显示菜单名称 */
    private String i18nKey;

    private Long pId;

    private List<MenuTreeVO> children = new ArrayList<>();
}
