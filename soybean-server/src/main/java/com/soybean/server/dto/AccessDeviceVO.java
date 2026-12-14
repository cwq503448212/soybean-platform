package com.soybean.server.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 门禁设备列表项
 */
@Data
public class AccessDeviceVO {

    private Long id;

    /** 门禁设备唯一长字符串 ID */
    private String deviceId;

    private String name;

    private String location;

    private String status;

    private String remark;

    private String createBy;

    private LocalDateTime createTime;

    private String updateBy;

    private LocalDateTime updateTime;
}
