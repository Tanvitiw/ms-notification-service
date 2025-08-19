package com.tsm.notificationservice.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tsm.notificationservice.interfaces.dto.NotificationRequest;
import com.tsm.notificationservice.interfaces.dto.NotificationResponse;
import com.tsm.notificationservice.interfaces.dto.BulkNotificationRequest;
import com.tsm.notificationservice.interfaces.dto.BulkNotificationResponse;
import com.tsm.notificationservice.infrastructure.repository.NotificationRepository;
import com.tsm.notificationservice.application.validator.NotificationValidator;
import com.tsm.notificationservice.interfaces.dto.NotificationStatusResponse;
import com.tsm.notificationservice.interfaces.dto.ResendNotificationResponse;
import com.tsm.notificationservice.domain.model.Notification;
import com.tsm.notificationservice.infrastructure.exception.ResourceNotFoundException;
import com.tsm.notificationservice.infrastructure.exception.InvalidRequestException;
import com.tsm.notificationservice.infrastructure.exception.DatabaseException;
import com.tsm.notificationservice.interfaces.dto.NotificationListResponse;
import com.tsm.notificationservice.interfaces.dto.UpdateNotificationRequest;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);
    private final NotificationRepository repository;
    private final NotificationValidator validator;
    private final ObjectMapper objectMapper;

    public NotificationServiceImpl(NotificationRepository repository,
                                   NotificationValidator validator,
                                   ObjectMapper objectMapper) {
        this.repository = repository;
        this.validator = validator;
        this.objectMapper = objectMapper;
    }

    @Override
    public NotificationResponse sendNotification(NotificationRequest request) throws JsonProcessingException {
        logger.info("Processing sendNotification request: {}", request.getType());
        validator.validateRequest(request);

        String recipientsJson = objectMapper.writeValueAsString(request.getRecipients());
        String placeholdersJson = request.getPlaceholders() != null
                ? objectMapper.writeValueAsString(request.getPlaceholders()) : null;

        Long notificationId = repository.createNotification(
                request.getType(),
                recipientsJson,
                request.getSubject(),
                request.getMessage(),
                request.getTemplateId(),
                placeholdersJson
        );

        NotificationResponse response = new NotificationResponse();
        response.setNotificationId(notificationId);
        response.setStatus("QUEUED");
        return response;
    }
    
    @Override
    public BulkNotificationResponse sendBulkNotifications(BulkNotificationRequest request) {
        logger.info("Processing bulk notification request: {}", request.getType());
        if (request.getRecipients() == null || request.getRecipients().isEmpty()) {
            throw new RuntimeException("At least one recipient is required for bulk notification");
        }

        int queuedCount = 0;
        for (String recipient : request.getRecipients()) {
            try {
                String recipientJson = objectMapper.writeValueAsString(List.of(recipient));
                String placeholdersJson = request.getPlaceholders() != null
                        ? objectMapper.writeValueAsString(request.getPlaceholders()) : null;

                repository.createNotification(
                        request.getType(),
                        recipientJson,
                        null, 
                        request.getMessage(),
                        request.getTemplateId(),
                        placeholdersJson
                );
                queuedCount++;
            } catch (Exception e) {
                logger.error("Failed to queue notification for recipient {}", recipient, e);
            }
        }

        BulkNotificationResponse response = new BulkNotificationResponse();
        response.setBatchId("BATCH_" + System.currentTimeMillis());
        response.setTotal(request.getRecipients().size());
        response.setQueued(queuedCount);

        return response;
    }
    
    @Override
    public NotificationStatusResponse getNotificationStatus(Long notificationId) {
        logger.info("Fetching notification status for ID: {}", notificationId);
        Notification n = repository.getNotificationById(notificationId);

        if (n == null) {
            throw new ResourceNotFoundException("Notification not found with ID: " + notificationId);
        }

        try {
            NotificationStatusResponse response = new NotificationStatusResponse();
            response.setNotificationId(n.getNotificationId());
            response.setType(n.getType());
            response.setRecipients(objectMapper.readValue(n.getRecipients(), List.class));
            response.setStatus(n.getStatus());
            response.setErrorMessage(n.getErrorMessage());
            response.setCreatedAt(n.getCreatedAt());
            response.setDeliveredAt(n.getDeliveredAt());
            return response;
        } catch (Exception e) {
            logger.error("Error parsing recipients JSON for notification {}", notificationId, e);
            throw new RuntimeException("Failed to parse notification recipients");
        }
    }
    
    @Override
    public ResendNotificationResponse resendNotification(Long notificationId) {
        logger.info("Resend notification request for ID: {}", notificationId);

       
        Notification existing = repository.getNotificationById(notificationId);
        if (existing == null) {
            throw new ResourceNotFoundException("Notification not found with ID: " + notificationId);
        }

        if ("DELIVERED".equalsIgnoreCase(existing.getStatus())) {
            throw new InvalidRequestException("Notification already delivered. Cannot resend.");
        }

        int updated = repository.updateNotificationStatus(notificationId, "RETRYING", null);
        if (updated == 0) {
            throw new DatabaseException("Failed to update notification status for ID: " + notificationId);
        }

        ResendNotificationResponse response = new ResendNotificationResponse();
        response.setNotificationId(notificationId);
        response.setStatus("RETRYING");

        return response;
    }
    
    @Override
    public List<NotificationListResponse> getAllNotifications(String type, String status) {
        logger.info("Fetching all notifications with filters type={} status={}", type, status);
        List<Notification> notifications = repository.getAllNotifications(type, status);

        return notifications.stream().map(n -> {
            try {
                NotificationListResponse dto = new NotificationListResponse();
                dto.setNotificationId(n.getNotificationId());
                dto.setType(n.getType());
                dto.setRecipients(objectMapper.readValue(n.getRecipients(), List.class));
                dto.setStatus(n.getStatus());
                dto.setErrorMessage(n.getErrorMessage());
                dto.setCreatedAt(n.getCreatedAt());
                return dto;
            } catch (Exception e) {
                logger.error("Error parsing recipients JSON for notification {}", n.getNotificationId(), e);
                throw new RuntimeException("Failed to parse recipients");
            }
        }).toList();
    }
    
    @Override
    public boolean updateNotification(Long notificationId, UpdateNotificationRequest request) {
        logger.info("Updating notification ID: {}", notificationId);

        try {
            String recipientsJson = request.getRecipients() != null
                    ? objectMapper.writeValueAsString(request.getRecipients())
                    : null;
            String placeholdersJson = request.getPlaceholders() != null
                    ? objectMapper.writeValueAsString(request.getPlaceholders())
                    : null;

            int rows = repository.updateNotification(
                    notificationId,
                    request.getType(),
                    recipientsJson,
                    request.getSubject(),
                    request.getMessage(),
                    request.getTemplateId(),
                    placeholdersJson,
                    request.getStatus(),
                    request.getErrorMessage()
            );

            if (rows == 0) {
                throw new ResourceNotFoundException("Notification not found with ID: " + notificationId);
            }
            return true;
        } catch (Exception e) {
            logger.error("Error while updating notification {}", notificationId, e);
            throw new DatabaseException("Failed to update notification");
        }
    }
    
    @Override
    public boolean deleteNotification(Long notificationId) {
        logger.info("Deleting notification ID: {}", notificationId);
        int rows = repository.deleteNotification(notificationId);
        if (rows == 0) {
            throw new ResourceNotFoundException("Notification not found with ID: " + notificationId);
        }
        return true;
    }

}
