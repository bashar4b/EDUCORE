package com.educore.service;

import com.educore.dao.TeacherDAO;
import com.educore.dao.TeacherDAOImpl;
import com.educore.dao.UserAccountDAO;
import com.educore.dao.UserAccountDAOImpl;
import com.educore.model.Permission;
import com.educore.model.Searchable;
import com.educore.model.Teacher;

import java.util.ArrayList;
import java.util.List;

public class TeacherService implements Searchable<Teacher> {

    private final TeacherDAO teacherDao = new TeacherDAOImpl();
    private final UserAccountDAO accountDao = new UserAccountDAOImpl();
    private final AuthService authService = new AuthService(accountDao);

    public void addTeacher(Teacher teacher, String username, String password) {
        SessionManager.require(Permission.MANAGE_TEACHERS);
        teacherDao.add(teacher);
        try {
            authService.register(username, password, "TEACHER", teacher.getTeacherId());
        } catch (RuntimeException e) {
            teacherDao.delete(teacher.getTeacherId());
            throw e;
        }
    }

    public void updateTeacher(Teacher teacher) {
        SessionManager.require(Permission.MANAGE_TEACHERS);
        teacherDao.update(teacher);
    }

    public void deleteTeacher(String teacherId) {
        SessionManager.require(Permission.MANAGE_TEACHERS);
        teacherDao.delete(teacherId);
        AccountHelper.deleteByPerson(accountDao, "TEACHER", teacherId);
    }

    public Teacher findById(String teacherId) {
        SessionManager.requireLogin();
        return teacherDao.findById(teacherId);
    }

    public List<Teacher> findAll() {
        SessionManager.require(Permission.MANAGE_TEACHERS);
        return teacherDao.findAll();
    }

    @Override
    public List<Teacher> search(String keyword) {
        SessionManager.require(Permission.MANAGE_TEACHERS);
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Teacher> result = new ArrayList<>();
        for (Teacher t : teacherDao.findAll()) {
            if (k.isEmpty() || matches(t, k)) {
                result.add(t);
            }
        }
        return result;
    }

    public List<Teacher> filterBySubject(String subject) {
        SessionManager.require(Permission.MANAGE_TEACHERS);
        List<Teacher> result = new ArrayList<>();
        for (Teacher t : teacherDao.findAll()) {
            if (t.getSubject().equalsIgnoreCase(subject)) {
                result.add(t);
            }
        }
        return result;
    }

    private boolean matches(Teacher t, String k) {
        return t.getFirstName().toLowerCase().contains(k)
                || t.getLastName().toLowerCase().contains(k)
                || t.getTeacherId().toLowerCase().contains(k)
                || t.getEmail().toLowerCase().contains(k)
                || t.getSubject().toLowerCase().contains(k);
    }
}