package com.soybean.server.dto;

import lombok.Data;

/**
 * 部门新增/编辑表单
 */
@Data
public class DepartmentForm {

    /** 上级部门 id，顶级为 0 或空 */
    private Long parentId;

    private String name;

    private String code;

    private String leader;

    private String phone;

    private Integer order;

    /** 1 启用、2 禁用 */
    private String status;

    private String remark;
}
