package com.educore.service;

import com.educore.dao.ExamDAO;
import com.educore.dao.ExamDAOImpl;
import com.educore.dao.GradeDAO;
import com.educore.dao.GradeDAOImpl;
import com.educore.model.Exam;
import com.educore.model.Grade;
import com.educore.model.Permission;

import java.util.ArrayList;
import java.util.List;

public class GradeService {

    private final ExamDAO examDao = new ExamDAOImpl();
    private final GradeDAO gradeDao = new GradeDAOImpl();
    private final StudentAccessGuard guard = new StudentAccessGuard();

    // ===== الامتحانات =====
    public void addExam(Exam exam) {
        SessionManager.require(Permission.MANAGE_GRADES);
        examDao.add(exam);
    }

    public void updateExam(Exam exam) {
        SessionManager.require(Permission.MANAGE_GRADES);
        examDao.update(exam);
    }

    public void deleteExam(String examId) {
        SessionManager.require(Permission.MANAGE_GRADES);
        examDao.delete(examId);
    }

    public List<Exam> findAllExams() {
        SessionManager.requireLogin();
        return examDao.findAll();
    }

    public List<Exam> findExamsByClass(String classId) {
        SessionManager.requireLogin();
        List<Exam> result = new ArrayList<>();
        for (Exam e : examDao.findAll()) {
            if (e.getClassId().equals(classId)) {
                result.add(e);
            }
        }
        return result;
    }

    // ===== العلامات =====
    public void addGrade(Grade grade) {
        SessionManager.require(Permission.MANAGE_GRADES);
        checkScore(grade);
        gradeDao.add(grade);
    }

    public void updateGrade(Grade grade) {
        SessionManager.require(Permission.MANAGE_GRADES);
        checkScore(grade);
        gradeDao.update(grade);
    }

    public void deleteGrade(String gradeId) {
        SessionManager.require(Permission.MANAGE_GRADES);
        gradeDao.delete(gradeId);
    }

    public List<Grade> findGradesByExam(String examId) {
        SessionManager.require(Permission.MANAGE_GRADES);
        List<Grade> result = new ArrayList<>();
        for (Grade g : gradeDao.findAll()) {
            if (g.getExamId().equals(examId)) {
                result.add(g);
            }
        }
        return result;
    }

    public List<Grade> findGradesByStudent(String studentId) {
        guard.check(studentId);
        List<Grade> result = new ArrayList<>();
        for (Grade g : gradeDao.findAll()) {
            if (g.getStudentId().equals(studentId)) {
                result.add(g);
            }
        }
        return result;
    }

    // المعدل كنسبة مئوية من العلامة العظمى لكل امتحان
    public double getAverageForStudent(String studentId) {
        List<Grade> grades = findGradesByStudent(studentId);
        if (grades.isEmpty()) {
            return 0.0;
        }
        double total = 0;
        for (Grade g : grades) {
            Exam exam = examDao.findById(g.getExamId());
            total += g.getScore() / exam.getMaxScore() * 100;
        }
        return total / grades.size();
    }

    // العلامة ما لازم تتجاوز العلامة العظمى للامتحان
    private void checkScore(Grade grade) {
        Exam exam = examDao.findById(grade.getExamId());
        if (grade.getScore() > exam.getMaxScore()) {
            throw new IllegalArgumentException(
                    "Score cannot exceed the exam maximum (" + exam.getMaxScore() + ")");
        }
    }
}