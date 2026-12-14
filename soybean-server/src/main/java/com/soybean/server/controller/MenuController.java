package com.soybean.server.controller;

import com.soybean.server.common.ApiResponse;
import com.soybean.server.common.PageResult;
import com.soybean.server.dto.ButtonTreeVO;
import com.soybean.server.dto.MenuForm;
import com.soybean.server.dto.MenuTreeVO;
import com.soybean.server.dto.MenuVO;
import com.soybean.server.dto.RoleButtonAuthForm;
import com.soybean.server.dto.RoleButtonAuthVO;
import com.soybean.server.dto.RoleHomeForm;
import com.soybean.server.dto.RoleMenuAuthForm;
import com.soybean.server.dto.RoleMenuAuthVO;
import com.soybean.server.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 菜单管理与角色授权接口，查询路径与前端 src/service/api/system-manage.ts 对应
 */
@RestController
@RequestMapping("/systemManage")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/getMenuList/v2")
    public ApiResponse<PageResult<MenuVO>> getMenuList(@RequestParam(defaultValue = "1") long current,
                                                       @RequestParam(defaultValue = "10") long size) {
        return ApiResponse.ok(menuService.page(current, size));
    }

    @GetMapping("/getMenuTree")
    public ApiResponse<List<MenuTreeVO>> getMenuTree() {
        return ApiResponse.ok(menuService.tree());
    }

    @GetMapping("/getAllPages")
    public ApiResponse<List<String>> getAllPages() {
        return ApiResponse.ok(menuService.allPages());
    }

    @PostMapping("/addMenu")
    public ApiResponse<Void> addMenu(@RequestBody MenuForm form) {
        menuService.add(form);

        return ApiResponse.ok();
    }

    @PutMapping("/updateMenu/{id}")
    public ApiResponse<Void> updateMenu(@PathVariable Long id, @RequestBody MenuForm form) {
        menuService.update(id, form);

        return ApiResponse.ok();
    }

    @DeleteMapping("/deleteMenu/{id}")
    public ApiResponse<Void> deleteMenu(@PathVariable Long id) {
        menuService.delete(id);

        return ApiResponse.ok();
    }

    @PostMapping("/batchDeleteMenu")
    public ApiResponse<Void> batchDeleteMenu(@RequestBody List<Long> ids) {
        menuService.batchDelete(ids);

        return ApiResponse.ok();
    }

    @GetMapping("/getRoleMenuAuth")
    public ApiResponse<RoleMenuAuthVO> getRoleMenuAuth(@RequestParam Long roleId) {
        return ApiResponse.ok(menuService.roleMenuAuth(roleId));
    }

    @PostMapping("/updateRoleMenuAuth")
    public ApiResponse<Void> updateRoleMenuAuth(@RequestBody RoleMenuAuthForm form) {
        menuService.updateRoleMenuAuth(form);

        return ApiResponse.ok();
    }

    @PostMapping("/updateRoleHome")
    public ApiResponse<Void> updateRoleHome(@RequestBody RoleHomeForm form) {
        menuService.updateRoleHome(form);

        return ApiResponse.ok();
    }

    @GetMapping("/getAllButtons")
    public ApiResponse<List<ButtonTreeVO>> getAllButtons() {
        return ApiResponse.ok(menuService.allButtons());
    }

    @GetMapping("/getRoleButtonAuth")
    public ApiResponse<RoleButtonAuthVO> getRoleButtonAuth(@RequestParam Long roleId) {
        return ApiResponse.ok(menuService.roleButtonAuth(roleId));
    }

    @PostMapping("/updateRoleButtonAuth")
    public ApiResponse<Void> updateRoleButtonAuth(@RequestBody RoleButtonAuthForm form) {
        menuService.updateRoleButtonAuth(form);

        return ApiResponse.ok();
    }
}
