package com.soybean.server.common;

/**
 * 响应码，需与前端 .env 中的配置保持一致：
 * VITE_SERVICE_SUCCESS_CODE=0000
 * VITE_SERVICE_LOGOUT_CODES=8888,8889
 * VITE_SERVICE_EXPIRED_TOKEN_CODES=9999,9998,3333
 */
public final class ResultCode {

    /** 成功 */
    public static final String SUCCESS = "0000";

    /** 业务异常（会以 message 提示用户） */
    public static final String BUSINESS_ERROR = "1001";

    /** 参数错误 */
    public static final String PARAM_ERROR = "1002";

    /** 服务器异常 */
    public static final String SERVER_ERROR = "5000";

    /** 未登录 / token 无效，前端会清空登录态并跳转登录页 */
    public static final String TOKEN_INVALID = "8888";

    /** token 过期，前端会自动刷新 token 后重试本次请求 */
    public static final String TOKEN_EXPIRED = "9999";

    private ResultCode() {
    }
}
