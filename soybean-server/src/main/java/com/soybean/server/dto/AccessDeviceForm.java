package com.soybean.server.dto;

import lombok.Data;

/**
 * 门禁设备新增/编辑表单
 */
@Data
public class AccessDeviceForm {

    private String name;

    private String location;

    /** 1 启用、2 禁用 */
    private String status;

    private String remark;
}
