package com.qingyan.education.common;

public class UserContext {

    private static ThreadLocal<String> userId = new ThreadLocal<>();
    private static ThreadLocal<Integer> role = new ThreadLocal<>();

    public static void setUserId(String userId) {
        UserContext.userId.set(userId);
    }

    public static String getUserId() {
        return userId.get();
    }

    public static void setRole(Integer role) {
        UserContext.role.set(role);
    }

    public static Integer getRole() {
        return role.get();
    }

    public static void remove() {
        userId.remove();
        role.remove();
    }
}