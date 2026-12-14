package com.soybean.server.controller;

import com.soybean.server.common.ApiResponse;
import com.soybean.server.dto.DepartmentForm;
import com.soybean.server.dto.DepartmentVO;
import com.soybean.server.service.DepartmentService;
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
 * 部门管理接口
 */
@RestController
@RequestMapping("/systemManage")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    @GetMapping("/getDepartmentTree")
    public ApiResponse<List<DepartmentVO>> getDepartmentTree() {
        return ApiResponse.ok(departmentService.tree());
    }

    @PostMapping("/addDepartment")
    public ApiResponse<Void> addDepartment(@RequestBody DepartmentForm form) {
        departmentService.add(form);

        return ApiResponse.ok();
    }

    @PutMapping("/updateDepartment/{id}")
    public ApiResponse<Void> updateDepartment(@PathVariable Long id, @RequestBody DepartmentForm form) {
        departmentService.update(id, form);

        return ApiResponse.ok();
    }

    @DeleteMapping("/deleteDepartment/{id}")
    public ApiResponse<Void> deleteDepartment(@PathVariable Long id) {
        departmentService.delete(id);

        return ApiResponse.ok();
    }

    @PostMapping("/batchDeleteDepartment")
    public ApiResponse<Void> batchDeleteDepartment(@RequestBody List<Long> ids) {
        departmentService.batchDelete(ids);

        return ApiResponse.ok();
    }
}
