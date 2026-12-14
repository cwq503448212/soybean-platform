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

/**
 * 角色与按钮的授权关系
 */
@Entity
@Table(name = "sys_role_button", uniqueConstraints = @UniqueConstraint(columnNames = {"role_id", "button_id"}))
@Getter
@Setter
public class SysRoleButton {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "role_id", nullable = false)
    private Long roleId;

    @Column(name = "button_id", nullable = false)
    private Long buttonId;
}
