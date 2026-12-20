package com.educore.service;

import com.educore.dao.NotificationDAO;
import com.educore.dao.NotificationDAOImpl;
import com.educore.dao.ParentDAO;
import com.educore.dao.ParentDAOImpl;
import com.educore.exception.AccessDeniedException;
import com.educore.model.Notifiable;
import com.educore.model.Notification;
import com.educore.model.Parent;
import com.educore.model.Permission;

import java.util.List;

public class NotificationService {

    private final NotificationDAO notificationDao = new NotificationDAOImpl();
    private final ParentDAO parentDao = new ParentDAOImpl();

    // يستدعيه النظام تلقائياً (دخول، خروج، غياب...) بدون فحص صلاحية
    public void notifyParentsOfStudent(String studentId, String message) {
        for (Parent parent : parentDao.findAll()) {
            if (parent.getStudentIds().contains(studentId)) {
                send(parent, message);
            }
        }
    }

    // يتعامل مع أي كائن Notifiable بدون ما يعرف نوعه
    public void send(Notifiable target, String message) {
        notificationDao.add(new Notification(target.getNotificationTargetId(), message));
    }

    public List<Notification> findForCurrentParent() {
        SessionManager.require(Permission.VIEW_NOTIFICATIONS);
        return notificationDao.findByParentId(SessionManager.getCurrentUser().getPersonId());
    }

    public List<Notification> findUnreadForCurrentParent() {
        SessionManager.require(Permission.VIEW_NOTIFICATIONS);
        return notificationDao.findUnreadByParentId(SessionManager.getCurrentUser().getPersonId());
    }

    public void markAsRead(int notificationId) {
        SessionManager.require(Permission.VIEW_NOTIFICATIONS);
        Notification notification = notificationDao.findById(notificationId);
        if (!notification.getParentId().equals(SessionManager.getCurrentUser().getPersonId())) {
            throw new AccessDeniedException("This notification is not yours");
        }
        notificationDao.markAsRead(notificationId);
    }
}