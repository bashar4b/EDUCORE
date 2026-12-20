package com.educore.service;

import com.educore.dao.EarlyDepartureDAO;
import com.educore.dao.EarlyDepartureDAOImpl;
import com.educore.dao.GateLogDAO;
import com.educore.dao.GateLogDAOImpl;
import com.educore.dao.StudentDAO;
import com.educore.dao.StudentDAOImpl;
import com.educore.model.EarlyDeparture;
import com.educore.model.GateLog;
import com.educore.model.Permission;
import com.educore.model.Student;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SecurityService {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final GateLogDAO gateLogDao = new GateLogDAOImpl();
    private final EarlyDepartureDAO earlyDepartureDao = new EarlyDepartureDAOImpl();
    private final StudentDAO studentDao = new StudentDAOImpl();
    private final NotificationService notificationService = new NotificationService();
    private final StudentAccessGuard guard = new StudentAccessGuard();

    // ===== دخول وخروج =====
    public GateLog recordEntry(String studentId) {
        return record(studentId, GateLog.ENTRY, "entered");
    }

    public GateLog recordExit(String studentId) {
        return record(studentId, GateLog.EXIT, "left");
    }

    private GateLog record(String studentId, String eventType, String verb) {
        SessionManager.require(Permission.MANAGE_GATE_LOG);
        Student student = studentDao.findById(studentId);   // يتأكد إن الطالب موجود

        boolean inside = isInside(studentId);
        if (GateLog.ENTRY.equals(eventType) && inside) {
            throw new IllegalStateException("Student is already inside the school");
        }
        if (GateLog.EXIT.equals(eventType) && !inside) {
            throw new IllegalStateException("Student is not inside the school, so he cannot exit");
        }

        GateLog log = new GateLog(studentId, eventType);
        gateLogDao.add(log);

        notificationService.notifyParentsOfStudent(studentId,
                student.getFirstName() + " " + verb + " school at "
                        + log.getEventTime().format(TIME_FORMAT));
        return log;
    }

    // الطالب داخل المدرسة فقط إذا آخر حركة له كانت ENTRY
    public boolean isInside(String studentId) {
        List<GateLog> logs = gateLogDao.findByStudentId(studentId);
        GateLog last = null;
        for (GateLog log : logs) {
            if (last == null || !log.getEventTime().isBefore(last.getEventTime())) {
                last = log;
            }
        }
        return last != null && GateLog.ENTRY.equals(last.getEventType());
    }

    public List<GateLog> findAllGateLogs() {
        SessionManager.require(Permission.MANAGE_GATE_LOG);
        return gateLogDao.findAll();
    }

    public List<GateLog> findGateLogsByStudent(String studentId) {
        guard.check(studentId);
        return gateLogDao.findByStudentId(studentId);
    }

    // ===== الخروج المبكر =====
    public EarlyDeparture requestEarlyDeparture(String studentId, String reason,
                                                LocalDateTime departureTime) {
        SessionManager.require(Permission.REQUEST_EARLY_DEPARTURE);
        guard.check(studentId);   // ولي الأمر يطلب لابنه فقط

        EarlyDeparture request = new EarlyDeparture(studentId, reason, departureTime);
        earlyDepartureDao.add(request);
        return request;
    }

    public List<EarlyDeparture> findPendingRequests() {
        SessionManager.require(Permission.APPROVE_EARLY_DEPARTURE);
        return earlyDepartureDao.findByStatus(EarlyDeparture.PENDING);
    }

    public List<EarlyDeparture> findAllRequests() {
        SessionManager.require(Permission.APPROVE_EARLY_DEPARTURE);
        return earlyDepartureDao.findAll();
    }

    public List<EarlyDeparture> findRequestsByStudent(String studentId) {
        guard.check(studentId);
        return earlyDepartureDao.findByStudentId(studentId);
    }

    public void approve(int requestId) {
        decide(requestId, EarlyDeparture.APPROVED, "approved");
    }

    public void reject(int requestId) {
        decide(requestId, EarlyDeparture.REJECTED, "rejected");
    }

    private void decide(int requestId, String newStatus, String word) {
        SessionManager.require(Permission.APPROVE_EARLY_DEPARTURE);
        EarlyDeparture request = earlyDepartureDao.findById(requestId);
        if (!EarlyDeparture.PENDING.equals(request.getStatus())) {
            throw new IllegalStateException("This request was already processed");
        }

        request.setStatus(newStatus);
        earlyDepartureDao.update(request);

        notificationService.notifyParentsOfStudent(request.getStudentId(),
                "Early departure request was " + word);
    }
}