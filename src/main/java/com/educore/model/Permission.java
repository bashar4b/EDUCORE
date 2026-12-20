package com.educore.model;

public enum Permission {
    // الأدمن
    MANAGE_STUDENTS,
    MANAGE_TEACHERS,
    MANAGE_PARENTS,
    MANAGE_CLASSROOMS,
    MANAGE_SUBJECTS,
    MANAGE_SCHEDULES,
    VIEW_STATISTICS,
    VIEW_REPORTS,
    EVALUATE_TEACHERS,
    MANAGE_GATE_LOG,
    APPROVE_EARLY_DEPARTURE,

    // الأدمن والمعلم (إضافة فقط)
    ADD_STUDENTS,
    ADD_PARENTS,

    // المعلم
    MANAGE_HOMEWORK,
    MANAGE_GRADES,
    MARK_ATTENDANCE,
    VIEW_STUDENTS,

    // الأدمن والمعلم
    VIEW_CHARTS,

    // الطالب
    VIEW_OWN_PROFILE,
    VIEW_OWN_GRADES,
    VIEW_OWN_SCHEDULE,
    VIEW_HOMEWORK,

    // ولي الأمر
    VIEW_CHILD_DATA,
    VIEW_NOTIFICATIONS,
    REQUEST_EARLY_DEPARTURE
}