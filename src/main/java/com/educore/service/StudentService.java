package com.educore.service;

import com.educore.dao.ParentDAO;
import com.educore.dao.ParentDAOImpl;
import com.educore.dao.StudentDAO;
import com.educore.dao.StudentDAOImpl;
import com.educore.dao.UserAccountDAO;
import com.educore.dao.UserAccountDAOImpl;
import com.educore.model.Parent;
import com.educore.model.Permission;
import com.educore.model.Searchable;
import com.educore.model.Student;

import java.util.ArrayList;
import java.util.List;

public class StudentService implements Searchable<Student> {

    private final StudentDAO studentDao = new StudentDAOImpl();
    private final ParentDAO parentDao = new ParentDAOImpl();
    private final UserAccountDAO accountDao = new UserAccountDAOImpl();
    private final AuthService authService = new AuthService(accountDao);
    private final StudentAccessGuard guard = new StudentAccessGuard();

    // الأدمن والمعلم يقدروا يضيفوا طالب مع حساب دخول
    public void addStudent(Student student, String username, String password) {
        SessionManager.require(Permission.ADD_STUDENTS);
        studentDao.add(student);
        try {
            authService.register(username, password, "STUDENT", student.getStudentId());
        } catch (RuntimeException e) {
            studentDao.delete(student.getStudentId());   // تراجع إذا فشل إنشاء الحساب
            throw e;
        }
    }

    public void updateStudent(Student student) {
        SessionManager.require(Permission.MANAGE_STUDENTS);
        studentDao.update(student);
    }

    public void deleteStudent(String studentId) {
        SessionManager.require(Permission.MANAGE_STUDENTS);
        studentDao.delete(studentId);
        AccountHelper.deleteByPerson(accountDao, "STUDENT", studentId);

        // نشيل الطالب من قوائم أبناء الأهل
        for (Parent parent : parentDao.findAll()) {
            if (parent.getStudentIds().contains(studentId)) {
                parent.removeStudentId(studentId);
                parentDao.update(parent);
            }
        }
    }

    public Student findById(String studentId) {
        guard.check(studentId);
        return studentDao.findById(studentId);
    }

    public List<Student> findAll() {
        SessionManager.requireAny(Permission.MANAGE_STUDENTS, Permission.VIEW_STUDENTS);
        return studentDao.findAll();
    }

    @Override
    public List<Student> search(String keyword) {
        SessionManager.requireAny(Permission.MANAGE_STUDENTS, Permission.VIEW_STUDENTS);
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Student> result = new ArrayList<>();
        for (Student s : studentDao.findAll()) {
            if (k.isEmpty() || matches(s, k)) {
                result.add(s);
            }
        }
        return result;
    }

    public List<Student> filterByClass(String className) {
        SessionManager.requireAny(Permission.MANAGE_STUDENTS, Permission.VIEW_STUDENTS);
        List<Student> result = new ArrayList<>();
        for (Student s : studentDao.findAll()) {
            if (s.getClassName().equalsIgnoreCase(className)) {
                result.add(s);
            }
        }
        return result;
    }

    private boolean matches(Student s, String k) {
        return s.getFirstName().toLowerCase().contains(k)
                || s.getLastName().toLowerCase().contains(k)
                || s.getStudentId().toLowerCase().contains(k)
                || s.getEmail().toLowerCase().contains(k)
                || s.getClassName().toLowerCase().contains(k);
    }
}