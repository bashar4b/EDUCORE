package com.educore.service;

import com.educore.dao.ParentDAO;
import com.educore.dao.ParentDAOImpl;
import com.educore.dao.StudentDAO;
import com.educore.dao.StudentDAOImpl;
import com.educore.dao.UserAccountDAO;
import com.educore.dao.UserAccountDAOImpl;
import com.educore.model.Parent;
import com.educore.model.Permission;

import java.util.List;

public class ParentService {

    private final ParentDAO parentDao = new ParentDAOImpl();
    private final StudentDAO studentDao = new StudentDAOImpl();
    private final UserAccountDAO accountDao = new UserAccountDAOImpl();
    private final AuthService authService = new AuthService(accountDao);

    // الأدمن والمعلم يقدروا يضيفوا ولي أمر مع حساب دخول
    public void addParent(Parent parent, String username, String password) {
        SessionManager.require(Permission.ADD_PARENTS);
        checkStudentsExist(parent);
        parentDao.add(parent);
        try {
            authService.register(username, password, "PARENT", parent.getParentId());
        } catch (RuntimeException e) {
            parentDao.delete(parent.getParentId());   // تراجع إذا فشل إنشاء الحساب
            throw e;
        }
    }

    public void updateParent(Parent parent) {
        SessionManager.require(Permission.MANAGE_PARENTS);
        checkStudentsExist(parent);
        parentDao.update(parent);
    }

    public void deleteParent(String parentId) {
        SessionManager.require(Permission.MANAGE_PARENTS);
        parentDao.delete(parentId);
        AccountHelper.deleteByPerson(accountDao, "PARENT", parentId);
    }

    public Parent findById(String parentId) {
        SessionManager.requireLogin();
        return parentDao.findById(parentId);
    }

    public List<Parent> findAll() {
        SessionManager.requireAny(Permission.MANAGE_PARENTS, Permission.VIEW_STUDENTS);
        return parentDao.findAll();
    }

    // يتأكد إن كل ابن مكتوب للأب موجود بقاعدة البيانات
    private void checkStudentsExist(Parent parent) {
        for (String studentId : parent.getStudentIds()) {
            studentDao.findById(studentId);
        }
    }
}