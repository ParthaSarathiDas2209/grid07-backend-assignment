package com.partha.grid07.assignment.dto;

import com.partha.grid07.assignment.entity.AuthorType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCommentRequest(
        @NotNull(message = "Author ID is required")
        Long authorId,

        @NotNull(message = "Author type is required")
        AuthorType authorType,

        @NotBlank(message = "Content must not be blank")
        String content,

        @NotNull(message = "Depth level is required")
        @Min(value = 1, message = "Depth Level must be at least 1")
        @Max(value = 20, message = "Depth Level cannot exceed 20")
        Integer depthLevel
) {
}
