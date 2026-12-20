package com.educore.service;

import com.educore.exception.AccessDeniedException;
import com.educore.model.Permission;
import com.educore.model.UserAccount;

public class SessionManager {

    private static UserAccount currentUser;

    private SessionManager() {
    }

    public static void login(UserAccount account) {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null");
        }
        currentUser = account;
    }

    public static void logout() {
        currentUser = null;
    }

    public static UserAccount getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean can(Permission permission) {
        return currentUser != null
                && RolePermissions.hasPermission(currentUser.getRole(), permission);
    }

    public static void requireLogin() {
        if (currentUser == null) {
            throw new AccessDeniedException("Please log in first");
        }
    }

    public static void require(Permission permission) {
        requireLogin();
        if (!can(permission)) {
            throw new AccessDeniedException("Access denied: " + permission);
        }
    }

    public static void requireAny(Permission... permissions) {
        requireLogin();
        for (Permission permission : permissions) {
            if (can(permission)) {
                return;
            }
        }
        throw new AccessDeniedException("Access denied");
    }
}