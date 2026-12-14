package com.soybean.server.dto;

import lombok.Data;

import java.util.List;

/**
 * 用户新增/编辑表单
 */
@Data
public class UserForm {

    private String userName;

    /** 1 男、2 女 */
    private String userGender;

    private String nickName;

    private String userPhone;

    private String userEmail;

    /** 1 启用、2 禁用 */
    private String status;

    /** 新增时为空则使用默认密码 123456；编辑时为空表示不修改密码 */
    private String password;

    /** 角色编码集合 */
    private List<String> userRoles;
}
