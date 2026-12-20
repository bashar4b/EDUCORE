package com.educore.service;

import com.educore.dao.ParentDAO;
import com.educore.dao.ParentDAOImpl;
import com.educore.exception.AccessDeniedException;
import com.educore.exception.NotFoundException;
import com.educore.model.Parent;
import com.educore.model.UserAccount;

public class StudentAccessGuard {

    private final ParentDAO parentDao = new ParentDAOImpl();

    public void check(String studentId) {
        SessionManager.requireLogin();
        UserAccount user = SessionManager.getCurrentUser();
        String role = user.getRole();

        if ("ADMIN".equals(role) || "TEACHER".equals(role)) {
            return;
        }
        if ("STUDENT".equals(role) && user.getPersonId().equals(studentId)) {
            return;
        }
        if ("PARENT".equals(role)) {
            try {
                Parent parent = parentDao.findById(user.getPersonId());
                if (parent.getStudentIds().contains(studentId)) {
                    return;
                }
            } catch (NotFoundException e) {
                // نكمل ونرفض الوصول
            }
        }
        throw new AccessDeniedException("You cannot access this student's data");
    }
}