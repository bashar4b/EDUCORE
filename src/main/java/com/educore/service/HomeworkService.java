package com.educore.service;

import com.educore.dao.HomeworkDAO;
import com.educore.dao.HomeworkDAOImpl;
import com.educore.model.Homework;
import com.educore.model.Permission;

import java.util.ArrayList;
import java.util.List;

public class HomeworkService {

    private final HomeworkDAO homeworkDao = new HomeworkDAOImpl();
    private final ClassroomService classroomService = new ClassroomService();

    public void addHomework(Homework homework) {
        SessionManager.require(Permission.MANAGE_HOMEWORK);
        homeworkDao.add(homework);
    }

    public void updateHomework(Homework homework) {
        SessionManager.require(Permission.MANAGE_HOMEWORK);
        homeworkDao.update(homework);
    }

    public void deleteHomework(String homeworkId) {
        SessionManager.require(Permission.MANAGE_HOMEWORK);
        homeworkDao.delete(homeworkId);
    }

    public List<Homework> findAll() {
        SessionManager.requireAny(Permission.MANAGE_HOMEWORK, Permission.VIEW_HOMEWORK);
        return homeworkDao.findAll();
    }

    public List<Homework> findByClass(String classId) {
        SessionManager.requireAny(Permission.MANAGE_HOMEWORK, Permission.VIEW_HOMEWORK);
        List<Homework> result = new ArrayList<>();
        for (Homework h : homeworkDao.findAll()) {
            if (h.getClassId().equals(classId)) {
                result.add(h);
            }
        }
        return result;
    }

    // واجبات صف الطالب (الطالب لنفسه، وولي الأمر لابنه)
    public List<Homework> findForStudent(String studentId) {
        String classId = classroomService.findClassIdOfStudent(studentId);
        List<Homework> result = new ArrayList<>();
        for (Homework h : homeworkDao.findAll()) {
            if (h.getClassId().equals(classId)) {
                result.add(h);
            }
        }
        return result;
    }
}