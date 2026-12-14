package com.soybean.server.controller;

import com.soybean.server.common.ApiResponse;
import com.soybean.server.dto.DictForm;
import com.soybean.server.dto.DictVO;
import com.soybean.server.service.DictService;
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
 * 字典管理接口
 */
@RestController
@RequestMapping("/systemManage")
@RequiredArgsConstructor
public class DictController {

    private final DictService dictService;

    @GetMapping("/getDictTree")
    public ApiResponse<List<DictVO>> getDictTree() {
        return ApiResponse.ok(dictService.tree());
    }

    @PostMapping("/addDict")
    public ApiResponse<Void> addDict(@RequestBody DictForm form) {
        dictService.add(form);

        return ApiResponse.ok();
    }

    @PutMapping("/updateDict/{id}")
    public ApiResponse<Void> updateDict(@PathVariable Long id, @RequestBody DictForm form) {
        dictService.update(id, form);

        return ApiResponse.ok();
    }

    @DeleteMapping("/deleteDict/{id}")
    public ApiResponse<Void> deleteDict(@PathVariable Long id) {
        dictService.delete(id);

        return ApiResponse.ok();
    }

    @PostMapping("/batchDeleteDict")
    public ApiResponse<Void> batchDeleteDict(@RequestBody List<Long> ids) {
        dictService.batchDelete(ids);

        return ApiResponse.ok();
    }
}
