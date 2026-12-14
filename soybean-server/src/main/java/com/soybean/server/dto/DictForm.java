package com.soybean.server.dto;

import lombok.Data;

/**
 * 字典新增/编辑表单
 */
@Data
public class DictForm {

    /** 上级字典 id，顶级为 0 或空 */
    private Long parentId;

    private String name;

    /** 字典编码，为空表示不设置 */
    private String code;

    private String value;

    private Integer order;

    /** 1 启用、2 禁用 */
    private String status;

    private String remark;
}
