package com.tsm.notificationservice.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tsm.notificationservice.interfaces.dto.NotificationRequest;
import com.tsm.notificationservice.interfaces.dto.NotificationResponse;
import com.tsm.notificationservice.interfaces.dto.BulkNotificationRequest;
import com.tsm.notificationservice.interfaces.dto.BulkNotificationResponse;
import com.tsm.notificationservice.interfaces.dto.NotificationStatusResponse;
import com.tsm.notificationservice.interfaces.dto.ResendNotificationResponse;
import java.util.List;
import com.tsm.notificationservice.interfaces.dto.NotificationListResponse;
import com.tsm.notificationservice.interfaces.dto.UpdateNotificationRequest;

public interface NotificationService {
	
    NotificationResponse sendNotification(NotificationRequest request) throws JsonProcessingException;
    
    BulkNotificationResponse sendBulkNotifications(BulkNotificationRequest request);
    
    NotificationStatusResponse getNotificationStatus(Long notificationId);
    
    ResendNotificationResponse resendNotification(Long notificationId);
    
    List<NotificationListResponse> getAllNotifications(String type, String status);
    
    boolean updateNotification(Long notificationId, UpdateNotificationRequest request);
    
    boolean deleteNotification(Long notificationId);


}
