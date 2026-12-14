package com.soybean.server.controller;

import com.soybean.server.common.ApiResponse;
import com.soybean.server.common.PageResult;
import com.soybean.server.dto.UserForm;
import com.soybean.server.dto.UserQuery;
import com.soybean.server.dto.UserVO;
import com.soybean.server.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户管理接口，查询路径与前端 src/service/api/system-manage.ts 对应
 */
@RestController
@RequestMapping("/systemManage")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/getUserList")
    public ApiResponse<PageResult<UserVO>> getUserList(UserQuery query) {
        return ApiResponse.ok(userService.page(query));
    }

    @PostMapping("/addUser")
    public ApiResponse<Void> addUser(@RequestBody UserForm form) {
        userService.add(form);

        return ApiResponse.ok();
    }

    @PutMapping("/updateUser/{id}")
    public ApiResponse<Void> updateUser(@PathVariable Long id, @RequestBody UserForm form) {
        userService.update(id, form);

        return ApiResponse.ok();
    }

    @DeleteMapping("/deleteUser/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id) {
        userService.delete(id);

        return ApiResponse.ok();
    }

    @PostMapping("/batchDeleteUser")
    public ApiResponse<Void> batchDeleteUser(@RequestBody List<Long> ids) {
        userService.batchDelete(ids);

        return ApiResponse.ok();
    }
}
