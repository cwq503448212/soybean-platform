package com.soybean.server.controller;

import com.soybean.server.common.ApiResponse;
import com.soybean.server.common.PageResult;
import com.soybean.server.dto.AccessRecordForm;
import com.soybean.server.dto.AccessRecordVO;
import com.soybean.server.service.AccessRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 门禁打卡记录接口
 */
@RestController
@RequestMapping("/systemManage")
@RequiredArgsConstructor
public class AccessRecordController {

    private final AccessRecordService recordService;

    @GetMapping("/getAccessRecordList")
    public ApiResponse<PageResult<AccessRecordVO>> getAccessRecordList(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String result,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return ApiResponse.ok(recordService.page(current, size, deviceId, keyword, result, direction, startDate, endDate));
    }

    @PostMapping("/addAccessRecord")
    public ApiResponse<Void> addAccessRecord(@RequestBody AccessRecordForm form) {
        recordService.add(form);

        return ApiResponse.ok();
    }

    @DeleteMapping("/deleteAccessRecord/{id}")
    public ApiResponse<Void> deleteAccessRecord(@PathVariable Long id) {
        recordService.delete(id);

        return ApiResponse.ok();
    }

    @PostMapping("/batchDeleteAccessRecord")
    public ApiResponse<Void> batchDeleteAccessRecord(@RequestBody List<Long> ids) {
        recordService.batchDelete(ids);

        return ApiResponse.ok();
    }
}
