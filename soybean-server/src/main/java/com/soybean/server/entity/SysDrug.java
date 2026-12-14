package com.soybean.server.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 药品档案
 */
@Entity
@Table(name = "sys_drug", uniqueConstraints = {
        @UniqueConstraint(columnNames = "drug_code"),
        @UniqueConstraint(columnNames = "approval_no")
})
@Getter
@Setter
public class SysDrug {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 药品编码，唯一，手工填写 */
    @Column(name = "drug_code", nullable = false, length = 50)
    private String drugCode;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /** 通用名 */
    @Column(name = "common_name", length = 100)
    private String commonName;

    /** 所属分类 id，指向 sys_drug_category */
    @Column(name = "category_id")
    private Long categoryId;

    /** 所属分类名称，保存时由 categoryId 联动写入 */
    @Column(name = "category", length = 50)
    private String category;

    /** 剂型，如片剂、胶囊、口服液 */
    @Column(name = "dosage_form", length = 50)
    private String dosageForm;

    /** 规格，如 0.5g*24片 */
    @Column(name = "spec", length = 100)
    private String spec;

    /** 单位，如盒、瓶、支 */
    @Column(name = "unit", length = 20)
    private String unit;

    @Column(name = "manufacturer", length = 150)
    private String manufacturer;

    /** 批准文号，唯一，可为空 */
    @Column(name = "approval_no", length = 60)
    private String approvalNo;

    /** 处方类型：1 处方药、2 非处方药 */
    @Column(name = "prescription_type", length = 1)
    private String prescriptionType;

    /** 参考单价 */
    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    /** 状态：1 启用、2 停用 */
    @Column(name = "status", length = 1)
    private String status;

    @Column(name = "remark", length = 255)
    private String remark;

    @Column(name = "create_by", length = 50)
    private String createBy;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_by", length = 50)
    private String updateBy;

    @Column(name = "update_time")
    private LocalDateTime updateTime;
}
