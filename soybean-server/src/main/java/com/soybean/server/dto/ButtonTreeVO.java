package com.soybean.server.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 按钮权限树节点：目录节点的 id 为负数（-菜单id），叶子节点为按钮
 */
@Data
public class ButtonTreeVO {

    private Long id;

    private String label;

    private String i18nKey;

    private String code;

    private List<ButtonTreeVO> children = new ArrayList<>();
}
