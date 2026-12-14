package com.soybean.server.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 门禁打卡记录列表项
 */
@Data
public class AccessRecordVO {

    private Long id;

    private String deviceId;

    private String deviceName;

    private Long employeeId;

    private String employeeCode;

    private String employeeName;

    private LocalDateTime recordTime;

    private String direction;

    private String result;

    private String credential;

    private String remark;

    private String createBy;

    private LocalDateTime createTime;
}
