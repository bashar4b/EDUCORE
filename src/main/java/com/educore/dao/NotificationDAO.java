package com.educore.dao;

import com.educore.model.Notification;

import java.util.List;

public interface NotificationDAO {

    void add(Notification notification);

    Notification findById(int id);

    List<Notification> findByParentId(String parentId);

    List<Notification> findUnreadByParentId(String parentId);

    void markAsRead(int id);

    void delete(int id);
}