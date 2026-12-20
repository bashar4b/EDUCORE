package com.educore.service;

import com.educore.model.Permission;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class RolePermissions {

    private static final Map<String, Set<Permission>> PERMISSIONS = new HashMap<>();

    static {
        PERMISSIONS.put("ADMIN", EnumSet.of(
                Permission.MANAGE_STUDENTS,
                Permission.MANAGE_TEACHERS,
                Permission.MANAGE_PARENTS,
                Permission.MANAGE_CLASSROOMS,
                Permission.MANAGE_SUBJECTS,
                Permission.MANAGE_SCHEDULES,
                Permission.VIEW_STATISTICS,
                Permission.VIEW_REPORTS,
                Permission.EVALUATE_TEACHERS,
                Permission.MANAGE_GATE_LOG,
                Permission.APPROVE_EARLY_DEPARTURE,
                Permission.ADD_STUDENTS,
                Permission.ADD_PARENTS,
                Permission.VIEW_CHARTS));

        PERMISSIONS.put("TEACHER", EnumSet.of(
                Permission.ADD_STUDENTS,
                Permission.ADD_PARENTS,
                Permission.MANAGE_HOMEWORK,
                Permission.MANAGE_GRADES,
                Permission.MARK_ATTENDANCE,
                Permission.VIEW_STUDENTS,
                Permission.VIEW_CHARTS));

        PERMISSIONS.put("STUDENT", EnumSet.of(
                Permission.VIEW_OWN_PROFILE,
                Permission.VIEW_OWN_GRADES,
                Permission.VIEW_OWN_SCHEDULE,
                Permission.VIEW_HOMEWORK));

        PERMISSIONS.put("PARENT", EnumSet.of(
                Permission.VIEW_CHILD_DATA,
                Permission.VIEW_NOTIFICATIONS,
                Permission.REQUEST_EARLY_DEPARTURE));
    }

    public static boolean hasPermission(String role, Permission permission) {
        Set<Permission> allowed = PERMISSIONS.get(role);
        return allowed != null && allowed.contains(permission);
    }

    public static Set<Permission> getPermissions(String role) {
        Set<Permission> allowed = PERMISSIONS.get(role);
        if (allowed == null) {
            return EnumSet.noneOf(Permission.class);
        }
        return EnumSet.copyOf(allowed);
    }
}