package com.soybean.server.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 药品新增/编辑表单
 */
@Data
public class DrugForm {

    /** 药品编码，唯一 */
    private String drugCode;

    private String name;

    /** 通用名 */
    private String commonName;

    /** 所属分类 id */
    private Long categoryId;

    private String dosageForm;

    private String spec;

    private String unit;

    private String manufacturer;

    /** 批准文号，唯一，可为空 */
    private String approvalNo;

    /** 1 处方药、2 非处方药 */
    private String prescriptionType;

    private BigDecimal price;

    /** 1 启用、2 停用 */
    private String status;

    private String remark;
}
