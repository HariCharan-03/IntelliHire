package com.intellihire.service;

import com.intellihire.dao.NotificationDAO;
import com.intellihire.model.Notification;

import java.util.List;

/**
 * Service managing user notifications and read statuses.
 */
public class NotificationService {
    private final NotificationDAO notificationDAO;

    public NotificationService() {
        this.notificationDAO = new NotificationDAO();
    }

    public List<Notification> getUserNotifications(int userId) {
        return notificationDAO.findByUserId(userId);
    }

    public int getUnreadCount(int userId) {
        return notificationDAO.countUnread(userId);
    }

    public void markAsRead(int notificationId) {
        notificationDAO.markAsRead(notificationId);
    }

    public void markAllAsRead(int userId) {
        notificationDAO.markAllAsRead(userId);
    }
}
