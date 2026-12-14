package com.soybean.server.controller;

import com.soybean.server.common.ApiResponse;
import com.soybean.server.common.PageResult;
import com.soybean.server.dto.RoleForm;
import com.soybean.server.dto.RoleOptionVO;
import com.soybean.server.dto.RoleQuery;
import com.soybean.server.dto.RoleVO;
import com.soybean.server.service.RoleService;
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
 * 角色管理接口，查询路径与前端 src/service/api/system-manage.ts 对应
 */
@RestController
@RequestMapping("/systemManage")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping("/getRoleList")
    public ApiResponse<PageResult<RoleVO>> getRoleList(RoleQuery query) {
        return ApiResponse.ok(roleService.page(query));
    }

    @GetMapping("/getAllRoles")
    public ApiResponse<List<RoleOptionVO>> getAllRoles() {
        return ApiResponse.ok(roleService.listAllEnabled());
    }

    @PostMapping("/addRole")
    public ApiResponse<Void> addRole(@RequestBody RoleForm form) {
        roleService.add(form);

        return ApiResponse.ok();
    }

    @PutMapping("/updateRole/{id}")
    public ApiResponse<Void> updateRole(@PathVariable Long id, @RequestBody RoleForm form) {
        roleService.update(id, form);

        return ApiResponse.ok();
    }

    @DeleteMapping("/deleteRole/{id}")
    public ApiResponse<Void> deleteRole(@PathVariable Long id) {
        roleService.delete(id);

        return ApiResponse.ok();
    }

    @PostMapping("/batchDeleteRole")
    public ApiResponse<Void> batchDeleteRole(@RequestBody List<Long> ids) {
        roleService.batchDelete(ids);

        return ApiResponse.ok();
    }
}
