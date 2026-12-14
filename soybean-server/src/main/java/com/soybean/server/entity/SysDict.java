package com.soybean.server.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 字典信息，通过 parentId 组成树形结构
 */
@Entity
@Table(name = "sys_dict")
@Getter
@Setter
public class SysDict {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 上级字典 id，顶级字典为 0 */
    @Column(name = "parent_id", nullable = false)
    private Long parentId = 0L;

    @Column(name = "dict_name", nullable = false, length = 50)
    private String name;

    /** 字典编码，全局唯一，可为空 */
    @Column(name = "dict_code", length = 50)
    private String code;

    /** 字典值 */
    @Column(name = "dict_value", length = 100)
    private String value;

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
