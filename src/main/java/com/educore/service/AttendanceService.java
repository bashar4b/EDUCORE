package com.educore.service;

import com.educore.dao.AttendanceDAO;
import com.educore.dao.AttendanceDAOImpl;
import com.educore.model.Attendance;
import com.educore.model.Permission;

import java.util.ArrayList;
import java.util.List;

public class AttendanceService {

    public static final String PRESENT = "PRESENT";
    public static final String ABSENT = "ABSENT";
    public static final String LATE = "LATE";

    private final AttendanceDAO attendanceDao = new AttendanceDAOImpl();
    private final NotificationService notificationService = new NotificationService();
    private final StudentAccessGuard guard = new StudentAccessGuard();

    public void markAttendance(Attendance attendance) {
        SessionManager.require(Permission.MARK_ATTENDANCE);
        attendanceDao.add(attendance);

        if (ABSENT.equals(attendance.getStatus())) {
            notificationService.notifyParentsOfStudent(attendance.getStudentId(),
                    "Your child was marked absent on " + attendance.getDate());
        }
    }

    public void updateAttendance(Attendance attendance) {
        SessionManager.require(Permission.MARK_ATTENDANCE);
        attendanceDao.update(attendance);
    }

    public void deleteAttendance(String attendanceId) {
        SessionManager.require(Permission.MARK_ATTENDANCE);
        attendanceDao.delete(attendanceId);
    }

    public List<Attendance> findByStudent(String studentId) {
        guard.check(studentId);
        List<Attendance> result = new ArrayList<>();
        for (Attendance a : attendanceDao.findAll()) {
            if (a.getStudentId().equals(studentId)) {
                result.add(a);
            }
        }
        return result;
    }

    public List<Attendance> findAll() {
        SessionManager.require(Permission.MARK_ATTENDANCE);
        return attendanceDao.findAll();
    }

    // نسبة الحضور (أي حالة غير الغياب تُحسب حضور)
    public double getAttendanceRate(String studentId) {
        List<Attendance> records = findByStudent(studentId);
        if (records.isEmpty()) {
            return 0.0;
        }
        int attended = 0;
        for (Attendance a : records) {
            if (!ABSENT.equals(a.getStatus())) {
                attended++;
            }
        }
        return attended * 100.0 / records.size();
    }
}