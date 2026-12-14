package com.soybean.server.dto;

import lombok.Data;

/**
 * 药品分类新增/编辑表单
 */
@Data
public class DrugCategoryForm {

    /** 上级分类 id，顶级为 0 或空 */
    private Long parentId;

    private String name;

    /** 分类编码，为空表示不设置 */
    private String code;

    private Integer order;

    /** 1 启用、2 禁用 */
    private String status;

    private String remark;
}
