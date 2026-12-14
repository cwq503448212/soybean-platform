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
import java.time.LocalDateTime;

/**
 * 药品分类，通过 parentId 组成树形结构
 */
@Entity
@Table(name = "sys_drug_category", uniqueConstraints = @UniqueConstraint(columnNames = "category_code"))
@Getter
@Setter
public class SysDrugCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 上级分类 id，顶级分类为 0 */
    @Column(name = "parent_id", nullable = false)
    private Long parentId = 0L;

    /** 分类名称，同级下不可重名 */
    @Column(name = "category_name", nullable = false, length = 50)
    private String name;

    /** 分类编码，全局唯一，可为空 */
    @Column(name = "category_code", length = 50)
    private String code;

    /** 排序，order 是 SQL 关键字，列名使用 sort_order */
    @Column(name = "sort_order")
    private Integer order;

    /** 状态：1 启用、2 禁用 */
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
