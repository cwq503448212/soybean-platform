package com.soybean.server.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 部门树节点
 */
@Data
public class DepartmentVO {

    private Long id;

    private Long parentId;

    private String name;

    private String code;

    private String leader;

    private String phone;

    private Integer order;

    private String status;

    private String remark;

    private String createBy;

    private LocalDateTime createTime;

    private String updateBy;

    private LocalDateTime updateTime;

    private List<DepartmentVO> children = new ArrayList<>();
}
