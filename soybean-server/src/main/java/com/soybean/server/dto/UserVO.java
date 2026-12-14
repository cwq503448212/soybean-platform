package com.soybean.server.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户列表行数据，对应前端 Api.SystemManage.User
 */
@Data
public class UserVO {

    private Long id;

    private String userName;

    /** 1 男、2 女 */
    private String userGender;

    private String nickName;

    private String userPhone;

    private String userEmail;

    /** 角色编码集合 */
    private List<String> userRoles;

    /** 1 启用、2 禁用 */
    private String status;

    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    private String updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
