package com.soybean.server.dto;

import lombok.Data;

/**
 * 用户列表查询参数，对应前端 Api.SystemManage.UserSearchParams
 */
@Data
public class UserQuery {

    private long current = 1;

    private long size = 10;

    private String userName;

    private String userGender;

    private String nickName;

    private String userPhone;

    private String userEmail;

    private String status;
}
