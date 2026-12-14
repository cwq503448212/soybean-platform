package com.soybean.server.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 员工新增/编辑表单
 */
@Data
public class EmployeeForm {

    private String code;

    private String name;

    /** 1 男、2 女 */
    private String sex;

    private Integer age;

    private String idcard;

    private String phone;

    private String email;

    /** 所属部门 id */
    private Long departmentId;

    private String position;

    private LocalDate hireDate;

    /** 1 有效、2 无效 */
    private String status;

    private String remark;
}
