package com.educore.service;

import com.educore.dao.AttendanceDAO;
import com.educore.dao.AttendanceDAOImpl;
import com.educore.dao.ClassroomDAO;
import com.educore.dao.ClassroomDAOImpl;
import com.educore.dao.ExamDAO;
import com.educore.dao.ExamDAOImpl;
import com.educore.dao.GradeDAO;
import com.educore.dao.GradeDAOImpl;
import com.educore.dao.ParentDAO;
import com.educore.dao.ParentDAOImpl;
import com.educore.dao.StudentDAO;
import com.educore.dao.StudentDAOImpl;
import com.educore.dao.SubjectDAO;
import com.educore.dao.SubjectDAOImpl;
import com.educore.dao.TeacherDAO;
import com.educore.dao.TeacherDAOImpl;
import com.educore.dao.TeacherEvaluationDAO;
import com.educore.dao.TeacherEvaluationDAOImpl;
import com.educore.exception.NotFoundException;
import com.educore.model.Attendance;
import com.educore.model.Exam;
import com.educore.model.Grade;
import com.educore.model.Permission;
import com.educore.model.Reportable;
import com.educore.model.Teacher;

import java.util.LinkedHashMap;
import java.util.Map;

public class ReportService {

    private final StudentDAO studentDao = new StudentDAOImpl();
    private final TeacherDAO teacherDao = new TeacherDAOImpl();
    private final ParentDAO parentDao = new ParentDAOImpl();
    private final ClassroomDAO classroomDao = new ClassroomDAOImpl();
    private final SubjectDAO subjectDao = new SubjectDAOImpl();
    private final ExamDAO examDao = new ExamDAOImpl();
    private final GradeDAO gradeDao = new GradeDAOImpl();
    private final AttendanceDAO attendanceDao = new AttendanceDAOImpl();
    private final TeacherEvaluationDAO evaluationDao = new TeacherEvaluationDAOImpl();

    private final GradeService gradeService = new GradeService();
    private final AttendanceService attendanceService = new AttendanceService();
    private final StudentAccessGuard guard = new StudentAccessGuard();

    // إحصائيات عامة للمدرسة
    public Map<String, Integer> getSchoolStatistics() {
        SessionManager.require(Permission.VIEW_STATISTICS);
        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("Students", studentDao.findAll().size());
        stats.put("Teachers", teacherDao.findAll().size());
        stats.put("Parents", parentDao.findAll().size());
        stats.put("Classrooms", classroomDao.findAll().size());
        stats.put("Subjects", subjectDao.findAll().size());
        stats.put("Exams", examDao.findAll().size());
        return stats;
    }

    // معدل العلامات (نسبة مئوية) لكل مادة، للرسم البياني
    public Map<String, Double> getAverageScoreBySubject() {
        SessionManager.requireAny(Permission.VIEW_REPORTS, Permission.VIEW_CHARTS);

        Map<String, double[]> totals = new LinkedHashMap<>();   // subjectId -> [المجموع، العدد]
        for (Grade grade : gradeDao.findAll()) {
            try {
                Exam exam = examDao.findById(grade.getExamId());
                double percent = grade.getScore() / exam.getMaxScore() * 100;
                double[] entry = totals.computeIfAbsent(exam.getSubjectId(), k -> new double[2]);
                entry[0] += percent;
                entry[1]++;
            } catch (NotFoundException ex) {
                // علامة لامتحان محذوف، نتجاهلها
            }
        }

        Map<String, Double> result = new LinkedHashMap<>();
        for (Map.Entry<String, double[]> entry : totals.entrySet()) {
            String name;
            try {
                name = subjectDao.findById(entry.getKey()).getName();
            } catch (NotFoundException ex) {
                name = entry.getKey();
            }
            result.put(name, entry.getValue()[0] / entry.getValue()[1]);
        }
        return result;
    }

    // عدد سجلات الحضور حسب الحالة، للرسم البياني
    public Map<String, Integer> getAttendanceSummary() {
        SessionManager.requireAny(Permission.VIEW_REPORTS, Permission.VIEW_CHARTS);
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Attendance a : attendanceDao.findAll()) {
            counts.merge(a.getStatus(), 1, Integer::sum);
        }
        return counts;
    }

    // متوسط تقييم كل معلم، للرسم البياني
    public Map<String, Double> getTeacherRatings() {
        SessionManager.requireAny(Permission.VIEW_REPORTS, Permission.EVALUATE_TEACHERS);
        Map<String, Double> ratings = new LinkedHashMap<>();
        for (Teacher teacher : teacherDao.findAll()) {
            double average = evaluationDao.getAverageScore(teacher.getTeacherId());
            if (average > 0) {
                ratings.put(teacher.getFirstName() + " " + teacher.getLastName(), average);
            }
        }
        return ratings;
    }

    // تقرير نصي لطالب (للأدمن، المعلم، الطالب نفسه، وولي أمره)
    public String getStudentReport(String studentId) {
        guard.check(studentId);

        // كائن Reportable: الطالب هو من يكتب الجزء الشخصي من تقريره
        Reportable reportable = studentDao.findById(studentId);

        int gradesCount = gradeService.findGradesByStudent(studentId).size();
        double average = gradeService.getAverageForStudent(studentId);
        double attendanceRate = attendanceService.getAttendanceRate(studentId);

        return reportable.generateReport() + "\n"
                + "Exams graded: " + gradesCount + "\n"
                + String.format("Average score: %.1f%%%n", average)
                + String.format("Attendance rate: %.1f%%", attendanceRate);
    }
}