package com.soybean.server.controller;

import com.soybean.server.common.ApiResponse;
import com.soybean.server.dto.DrugCategoryForm;
import com.soybean.server.dto.DrugCategoryVO;
import com.soybean.server.service.DrugCategoryService;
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
 * 药品分类接口
 */
@RestController
@RequestMapping("/drugManage")
@RequiredArgsConstructor
public class DrugCategoryController {

    private final DrugCategoryService drugCategoryService;

    @GetMapping("/getDrugCategoryTree")
    public ApiResponse<List<DrugCategoryVO>> getDrugCategoryTree() {
        return ApiResponse.ok(drugCategoryService.tree());
    }

    @PostMapping("/addDrugCategory")
    public ApiResponse<Void> addDrugCategory(@RequestBody DrugCategoryForm form) {
        drugCategoryService.add(form);

        return ApiResponse.ok();
    }

    @PutMapping("/updateDrugCategory/{id}")
    public ApiResponse<Void> updateDrugCategory(@PathVariable Long id, @RequestBody DrugCategoryForm form) {
        drugCategoryService.update(id, form);

        return ApiResponse.ok();
    }

    @DeleteMapping("/deleteDrugCategory/{id}")
    public ApiResponse<Void> deleteDrugCategory(@PathVariable Long id) {
        drugCategoryService.delete(id);

        return ApiResponse.ok();
    }

    @PostMapping("/batchDeleteDrugCategory")
    public ApiResponse<Void> batchDeleteDrugCategory(@RequestBody List<Long> ids) {
        drugCategoryService.batchDelete(ids);

        return ApiResponse.ok();
    }
}
