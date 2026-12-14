package com.soybean.server.common;

/**
 * 当前登录用户上下文，由 AuthInterceptor 在请求进入时写入、请求结束时清理
 */
public final class UserContext {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();

    private static final ThreadLocal<String> USER_NAME = new ThreadLocal<>();

    /** 系统操作（数据初始化、无登录态）时使用的操作人 */
    public static final String SYSTEM_OPERATOR = "system";

    private UserContext() {
    }

    public static void set(Long userId, String userName) {
        USER_ID.set(userId);
        USER_NAME.set(userName);
    }

    public static Long getUserId() {
        return USER_ID.get();
    }

    public static String getUserName() {
        return USER_NAME.get();
    }

    public static String getOperator() {
        String userName = USER_NAME.get();

        return userName == null || userName.isEmpty() ? SYSTEM_OPERATOR : userName;
    }

    public static void clear() {
        USER_ID.remove();
        USER_NAME.remove();
    }
}
