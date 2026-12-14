package com.soybean.server.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 员工列表项
 */
@Data
public class EmployeeVO {

    private Long id;

    private String code;

    private String name;

    private String sex;

    private Integer age;

    private String idcard;

    private String phone;

    private String email;

    /** 所属部门 id */
    private Long departmentId;

    /** 所属部门名称 */
    private String department;

    private String position;

    private LocalDate hireDate;

    private String status;

    private String remark;

    private String createBy;

    private LocalDateTime createTime;

    private String updateBy;

    private LocalDateTime updateTime;
}
