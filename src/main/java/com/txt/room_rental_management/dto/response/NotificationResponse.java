package com.txt.room_rental_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private Long id;
    private String title;
    private String content;
    private String type;
    private String targetType;
    private Long targetId;
    private Boolean isUrgent;
    private LocalDateTime sentAt;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private Boolean isRead;
}
