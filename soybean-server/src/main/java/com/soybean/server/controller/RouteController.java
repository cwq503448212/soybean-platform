package com.soybean.server.controller;

import com.soybean.server.common.ApiResponse;
import com.soybean.server.common.UserContext;
import com.soybean.server.dto.UserRouteVO;
import com.soybean.server.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 动态路由接口，对应前端 src/service/api/route.ts
 */
@RestController
@RequestMapping("/route")
@RequiredArgsConstructor
public class RouteController {

    private final MenuService menuService;

    @GetMapping("/getConstantRoutes")
    public ApiResponse<List<Map<String, Object>>> getConstantRoutes() {
        return ApiResponse.ok(menuService.constantRoutes());
    }

    @GetMapping("/getUserRoutes")
    public ApiResponse<UserRouteVO> getUserRoutes() {
        return ApiResponse.ok(menuService.userRoutes(UserContext.getUserId()));
    }

    @GetMapping("/isRouteExist")
    public ApiResponse<Boolean> isRouteExist(@RequestParam String routeName) {
        return ApiResponse.ok(menuService.routeExists(routeName));
    }
}
