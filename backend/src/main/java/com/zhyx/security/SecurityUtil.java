package com.zhyx.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtil {

    public static JwtUserDetails getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof JwtUserDetails) {
            return (JwtUserDetails) auth.getPrincipal();
        }
        return null;
    }

    public static String getCurrentUserId() {
        JwtUserDetails user = getCurrentUser();
        return user != null ? user.getUserId() : null;
    }

    public static String getCurrentUserRole() {
        JwtUserDetails user = getCurrentUser();
        return user != null ? user.getRole() : null;
    }

    public static String getCurrentUserBoxId() {
        JwtUserDetails user = getCurrentUser();
        return user != null ? user.getBoxId() : null;
    }

    public static boolean isBreeder() {
        return "养殖员".equals(getCurrentUserRole());
    }

    /**
     * Checks whether the current user can access the given boxId.
     * Admin and farm manager can access any box.
     * Breeder can only access their own boxId.
     * Throws AccessDeniedException which results in HTTP 403.
     */
    public static void checkBoxAccess(String targetBoxId) {
        JwtUserDetails user = getCurrentUser();
        if (user == null) {
            throw new AccessDeniedException("未登录");
        }
        String role = user.getRole();
        // Admin and farm manager can access any box
        if ("管理员".equals(role) || "场长".equals(role)) {
            return;
        }
        // Breeder: only their own box
        if ("养殖员".equals(role)) {
            String myBoxId = user.getBoxId();
            if (myBoxId == null || myBoxId.isEmpty()) {
                throw new AccessDeniedException("权限不足：养殖员未分配网箱");
            }
            if (!myBoxId.equals(targetBoxId)) {
                throw new AccessDeniedException("权限不足：只能操作自己负责的网箱");
            }
            return;
        }
        throw new AccessDeniedException("权限不足：未知角色");
    }
}
