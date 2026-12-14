package com.soybean.server.controller;

import com.soybean.server.common.ApiResponse;
import com.soybean.server.common.PageResult;
import com.soybean.server.dto.EmployeeForm;
import com.soybean.server.dto.EmployeeVO;
import com.soybean.server.service.EmployeeService;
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
 * 员工管理接口
 */
@RestController
@RequestMapping("/systemManage")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping("/getEmployeeList")
    public ApiResponse<PageResult<EmployeeVO>> getEmployeeList(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        return ApiResponse.ok(employeeService.page(current, size, keyword, status));
    }

    @PostMapping("/addEmployee")
    public ApiResponse<Void> addEmployee(@RequestBody EmployeeForm form) {
        employeeService.add(form);

        return ApiResponse.ok();
    }

    @PutMapping("/updateEmployee/{id}")
    public ApiResponse<Void> updateEmployee(@PathVariable Long id, @RequestBody EmployeeForm form) {
        employeeService.update(id, form);

        return ApiResponse.ok();
    }

    @DeleteMapping("/deleteEmployee/{id}")
    public ApiResponse<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.delete(id);

        return ApiResponse.ok();
    }

    @PostMapping("/batchDeleteEmployee")
    public ApiResponse<Void> batchDeleteEmployee(@RequestBody List<Long> ids) {
        employeeService.batchDelete(ids);

        return ApiResponse.ok();
    }
}
