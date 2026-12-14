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
 * 门禁设备
 */
@Entity
@Table(name = "sys_access_device", uniqueConstraints = @UniqueConstraint(columnNames = "device_id"))
@Getter
@Setter
public class SysAccessDevice {

    /** 自增数字主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 门禁设备唯一长字符串 ID，由系统生成 UUID */
    @Column(name = "device_id", nullable = false, length = 64)
    private String deviceId;

    /** 设备名称 */
    @Column(name = "device_name", nullable = false, length = 100)
    private String name;

    /** 安装位置 */
    @Column(name = "location", length = 200)
    private String location;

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
