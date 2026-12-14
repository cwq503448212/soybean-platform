package com.soybean.server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 用户动态路由，对应前端 Api.Route.UserRoute
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRouteVO {

    private List<Map<String, Object>> routes;

    /** 首页路由名称 */
    private String home;
}
