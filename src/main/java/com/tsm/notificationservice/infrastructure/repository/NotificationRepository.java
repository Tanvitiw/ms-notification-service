package com.tsm.notificationservice.infrastructure.repository;

import com.tsm.notificationservice.domain.model.Notification;
import java.util.List;

public interface NotificationRepository {
    Long createNotification(String type, String recipients, String subject,
                            String message, String templateId, String placeholders);
    
    Notification getNotificationById(Long notificationId);
    
    int updateNotificationStatus(Long notificationId, String status, String errorMessage);
    
    List<Notification> getAllNotifications(String type, String status);
    
    int updateNotification(Long notificationId, String type, String recipients, String subject,
            String message, String templateId, String placeholders,
            String status, String errorMessage);
    
    int deleteNotification(Long notificationId);

}
