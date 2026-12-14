package com.soybean.server.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 药品档案展示对象
 */
@Data
public class DrugVO {

    private Long id;

    private String drugCode;

    private String name;

    private String commonName;

    private Long categoryId;

    private String category;

    private String dosageForm;

    private String spec;

    private String unit;

    private String manufacturer;

    private String approvalNo;

    private String prescriptionType;

    private BigDecimal price;

    private String status;

    private String remark;

    private String createBy;

    private LocalDateTime createTime;

    private String updateBy;

    private LocalDateTime updateTime;
}
