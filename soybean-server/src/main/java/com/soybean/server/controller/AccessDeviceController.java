package com.soybean.server.controller;

import com.soybean.server.common.ApiResponse;
import com.soybean.server.common.PageResult;
import com.soybean.server.dto.AccessDeviceForm;
import com.soybean.server.dto.AccessDeviceVO;
import com.soybean.server.service.AccessDeviceService;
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
 * 门禁设备管理接口
 */
@RestController
@RequestMapping("/systemManage")
@RequiredArgsConstructor
public class AccessDeviceController {

    private final AccessDeviceService deviceService;

    @GetMapping("/getAccessDeviceList")
    public ApiResponse<PageResult<AccessDeviceVO>> getAccessDeviceList(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        return ApiResponse.ok(deviceService.page(current, size, keyword, status));
    }

    @GetMapping("/getAllAccessDevices")
    public ApiResponse<List<AccessDeviceVO>> getAllAccessDevices() {
        return ApiResponse.ok(deviceService.listAll());
    }

    @PostMapping("/addAccessDevice")
    public ApiResponse<Void> addAccessDevice(@RequestBody AccessDeviceForm form) {
        deviceService.add(form);

        return ApiResponse.ok();
    }

    @PutMapping("/updateAccessDevice/{id}")
    public ApiResponse<Void> updateAccessDevice(@PathVariable Long id, @RequestBody AccessDeviceForm form) {
        deviceService.update(id, form);

        return ApiResponse.ok();
    }

    @DeleteMapping("/deleteAccessDevice/{id}")
    public ApiResponse<Void> deleteAccessDevice(@PathVariable Long id) {
        deviceService.delete(id);

        return ApiResponse.ok();
    }

    @PostMapping("/batchDeleteAccessDevice")
    public ApiResponse<Void> batchDeleteAccessDevice(@RequestBody List<Long> ids) {
        deviceService.batchDelete(ids);

        return ApiResponse.ok();
    }
}
