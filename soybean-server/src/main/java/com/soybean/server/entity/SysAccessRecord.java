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
 * 门禁打卡记录
 */
@Entity
@Table(name = "sys_access_record")
@Getter
@Setter
public class SysAccessRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 门禁设备唯一长字符串 ID */
    @Column(name = "device_id", nullable = false, length = 64)
    private String deviceId;

    /** 门禁设备名称，打卡时快照 */
    @Column(name = "device_name", length = 100)
    private String deviceName;

    /** 关联员工 id */
    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    /** 员工工号，打卡时快照 */
    @Column(name = "employee_code", length = 50)
    private String employeeCode;

    /** 员工姓名，打卡时快照 */
    @Column(name = "employee_name", length = 50)
    private String employeeName;

    /** 打卡时间 */
    @Column(name = "record_time", nullable = false)
    private LocalDateTime recordTime;

    /** 出入方向：1 进、2 出 */
    @Column(name = "direction", length = 1)
    private String direction;

    /** 通行结果：1 成功、2 失败 */
    @Column(name = "result", length = 1)
    private String result;

    /** 凭证号（卡号 / 工号等） */
    @Column(name = "credential", length = 50)
    private String credential;

    @Column(name = "remark", length = 255)
    private String remark;

    @Column(name = "create_by", length = 50)
    private String createBy;

    @Column(name = "create_time")
    private LocalDateTime createTime;
}
