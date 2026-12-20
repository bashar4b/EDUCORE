package com.educore.service;

import com.educore.dao.TeacherDAO;
import com.educore.dao.TeacherDAOImpl;
import com.educore.dao.TeacherEvaluationDAO;
import com.educore.dao.TeacherEvaluationDAOImpl;
import com.educore.model.Permission;
import com.educore.model.TeacherEvaluation;

import java.util.List;

public class EvaluationService {

    private final TeacherEvaluationDAO evaluationDao = new TeacherEvaluationDAOImpl();
    private final TeacherDAO teacherDao = new TeacherDAOImpl();

    public TeacherEvaluation addEvaluation(String teacherId, int score, String comment) {
        SessionManager.require(Permission.EVALUATE_TEACHERS);
        teacherDao.findById(teacherId);   // يتأكد إن المعلم موجود

        TeacherEvaluation evaluation = new TeacherEvaluation(teacherId, score, comment);
        evaluationDao.add(evaluation);
        return evaluation;
    }

    public void deleteEvaluation(int id) {
        SessionManager.require(Permission.EVALUATE_TEACHERS);
        evaluationDao.delete(id);
    }

    public List<TeacherEvaluation> findAll() {
        SessionManager.requireAny(Permission.EVALUATE_TEACHERS, Permission.VIEW_REPORTS);
        return evaluationDao.findAll();
    }

    public List<TeacherEvaluation> findByTeacher(String teacherId) {
        SessionManager.requireAny(Permission.EVALUATE_TEACHERS, Permission.VIEW_REPORTS);
        return evaluationDao.findByTeacherId(teacherId);
    }

    public double getAverageScore(String teacherId) {
        SessionManager.requireAny(Permission.EVALUATE_TEACHERS, Permission.VIEW_REPORTS);
        return evaluationDao.getAverageScore(teacherId);
    }
}