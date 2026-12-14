package com.soybean.server.controller;

import com.soybean.server.common.ApiResponse;
import com.soybean.server.common.PageResult;
import com.soybean.server.dto.DrugForm;
import com.soybean.server.dto.DrugVO;
import com.soybean.server.service.DrugService;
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
 * 药品档案接口
 */
@RestController
@RequestMapping("/drugManage")
@RequiredArgsConstructor
public class DrugController {

    private final DrugService drugService;

    @GetMapping("/getDrugList")
    public ApiResponse<PageResult<DrugVO>> getDrugList(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String prescriptionType,
            @RequestParam(required = false) String status) {
        return ApiResponse.ok(drugService.page(current, size, keyword, categoryId, prescriptionType, status));
    }

    @PostMapping("/addDrug")
    public ApiResponse<Void> addDrug(@RequestBody DrugForm form) {
        drugService.add(form);

        return ApiResponse.ok();
    }

    @PutMapping("/updateDrug/{id}")
    public ApiResponse<Void> updateDrug(@PathVariable Long id, @RequestBody DrugForm form) {
        drugService.update(id, form);

        return ApiResponse.ok();
    }

    @DeleteMapping("/deleteDrug/{id}")
    public ApiResponse<Void> deleteDrug(@PathVariable Long id) {
        drugService.delete(id);

        return ApiResponse.ok();
    }

    @PostMapping("/batchDeleteDrug")
    public ApiResponse<Void> batchDeleteDrug(@RequestBody List<Long> ids) {
        drugService.batchDelete(ids);

        return ApiResponse.ok();
    }
}
