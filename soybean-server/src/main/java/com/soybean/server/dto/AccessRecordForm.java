package com.soybean.server.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 门禁打卡记录新增表单
 */
@Data
public class AccessRecordForm {

    /** 门禁设备唯一长字符串 ID */
    private String deviceId;

    /** 员工 id */
    private Long employeeId;

    /** 打卡时间，为空时取当前时间 */
    private LocalDateTime recordTime;

    /** 1 进、2 出 */
    private String direction;

    /** 1 成功、2 失败 */
    private String result;

    private String credential;

    private String remark;
}
