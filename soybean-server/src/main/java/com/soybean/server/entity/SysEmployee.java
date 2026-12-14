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
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 员工信息
 */
@Entity
@Table(name = "sys_employee", uniqueConstraints = @UniqueConstraint(columnNames = "code"))
@Getter
@Setter
public class SysEmployee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 员工工号，唯一 */
    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    /** 性别：1 男、2 女 */
    @Column(name = "sex", length = 1)
    private String sex;

    @Column(name = "age")
    private Integer age;

    @Column(name = "idcard", length = 30)
    private String idcard;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "email", length = 100)
    private String email;

    /** 所属部门 id，指向 sys_department */
    @Column(name = "department_id")
    private Long departmentId;

    /** 所属部门名称，保存时由 departmentId 联动写入 */
    @Column(name = "department", length = 50)
    private String department;

    @Column(name = "position", length = 50)
    private String position;

    /** 入职日期 */
    @Column(name = "hire_date")
    private LocalDate hireDate;

    /** 状态：1 有效、2 无效 */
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
