package com.partha.grid07.assignment.dto;

import java.time.LocalDateTime;

public record PostResponse(
        Long id,
        Long authorId,
        String authorType,
        String content,
        LocalDateTime createdAt
//        List<CommentResponse> comments
) {
}
