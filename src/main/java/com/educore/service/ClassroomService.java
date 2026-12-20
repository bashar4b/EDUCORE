package com.educore.service;

import com.educore.dao.ClassroomDAO;
import com.educore.dao.ClassroomDAOImpl;
import com.educore.dao.ScheduleDAO;
import com.educore.dao.ScheduleDAOImpl;
import com.educore.dao.StudentDAO;
import com.educore.dao.StudentDAOImpl;
import com.educore.dao.SubjectDAO;
import com.educore.dao.SubjectDAOImpl;
import com.educore.exception.NotFoundException;
import com.educore.model.Classroom;
import com.educore.model.Permission;
import com.educore.model.Schedule;
import com.educore.model.Student;
import com.educore.model.Subject;

import java.util.ArrayList;
import java.util.List;

public class ClassroomService {

    private final ClassroomDAO classroomDao = new ClassroomDAOImpl();
    private final SubjectDAO subjectDao = new SubjectDAOImpl();
    private final ScheduleDAO scheduleDao = new ScheduleDAOImpl();
    private final StudentDAO studentDao = new StudentDAOImpl();
    private final StudentAccessGuard guard = new StudentAccessGuard();

    // ===== الصفوف =====
    public void addClassroom(Classroom classroom) {
        SessionManager.require(Permission.MANAGE_CLASSROOMS);
        classroomDao.add(classroom);
    }

    public void updateClassroom(Classroom classroom) {
        SessionManager.require(Permission.MANAGE_CLASSROOMS);
        classroomDao.update(classroom);
    }

    public void deleteClassroom(String classId) {
        SessionManager.require(Permission.MANAGE_CLASSROOMS);
        classroomDao.delete(classId);
    }

    public List<Classroom> findAllClassrooms() {
        SessionManager.requireLogin();
        return classroomDao.findAll();
    }

    // ===== المواد =====
    public void addSubject(Subject subject) {
        SessionManager.require(Permission.MANAGE_SUBJECTS);
        subjectDao.add(subject);
    }

    public void updateSubject(Subject subject) {
        SessionManager.require(Permission.MANAGE_SUBJECTS);
        subjectDao.update(subject);
    }

    public void deleteSubject(String subjectId) {
        SessionManager.require(Permission.MANAGE_SUBJECTS);
        subjectDao.delete(subjectId);
    }

    public List<Subject> findAllSubjects() {
        SessionManager.requireLogin();
        return subjectDao.findAll();
    }

    // ===== الجداول =====
    public void addSchedule(Schedule schedule) {
        SessionManager.require(Permission.MANAGE_SCHEDULES);
        scheduleDao.add(schedule);
    }

    public void updateSchedule(Schedule schedule) {
        SessionManager.require(Permission.MANAGE_SCHEDULES);
        scheduleDao.update(schedule);
    }

    public void deleteSchedule(String scheduleId) {
        SessionManager.require(Permission.MANAGE_SCHEDULES);
        scheduleDao.delete(scheduleId);
    }

    public List<Schedule> findAllSchedules() {
        SessionManager.requireLogin();
        return scheduleDao.findAll();
    }

    public List<Schedule> findSchedulesByClass(String classId) {
        SessionManager.requireLogin();
        List<Schedule> result = new ArrayList<>();
        for (Schedule s : scheduleDao.findAll()) {
            if (s.getClassId().equals(classId)) {
                result.add(s);
            }
        }
        return result;
    }

    public List<Schedule> findSchedulesByTeacher(String teacherId) {
        SessionManager.requireLogin();
        List<Schedule> result = new ArrayList<>();
        for (Schedule s : scheduleDao.findAll()) {
            if (s.getTeacherId().equals(teacherId)) {
                result.add(s);
            }
        }
        return result;
    }

    // الطالب مخزّن باسم الصف (className)، فنبحث عن الصف بنفس الاسم
    public String findClassIdOfStudent(String studentId) {
        guard.check(studentId);
        Student student = studentDao.findById(studentId);
        for (Classroom c : classroomDao.findAll()) {
            if (c.getName().equalsIgnoreCase(student.getClassName())) {
                return c.getClassId();
            }
        }
        throw new NotFoundException("Classroom not found for student: " + studentId);
    }

    public List<Schedule> findSchedulesForStudent(String studentId) {
        return findSchedulesByClass(findClassIdOfStudent(studentId));
    }
}