package com.partha.grid07.assignment.dto;

import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        Long authorId,
        String authorType,
        String content,
        Integer depthLevel,
        LocalDateTime createdAt
) {
}
