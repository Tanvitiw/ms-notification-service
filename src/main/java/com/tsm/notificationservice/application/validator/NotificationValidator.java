package com.tsm.notificationservice.application.validator;

import com.tsm.notificationservice.interfaces.dto.NotificationRequest;
import com.tsm.notificationservice.infrastructure.exception.InvalidRequestException;
import org.springframework.stereotype.Component;

@Component
public class NotificationValidator {

    public void validateRequest(NotificationRequest request) {
        if (request.getType() == null || request.getType().isBlank()) {
            throw new InvalidRequestException("Notification type is required");
        }
        if (request.getRecipients() == null || request.getRecipients().isEmpty()) {
            throw new InvalidRequestException("At least one recipient is required");
        }
        if ("EMAIL".equalsIgnoreCase(request.getType())
                && (request.getSubject() == null || request.getSubject().isBlank())) {
            throw new InvalidRequestException("Subject is required for EMAIL notifications");
        }
        if (request.getMessage() == null || request.getMessage().isBlank()) {
            throw new InvalidRequestException("Message is required");
        }
    }
}
