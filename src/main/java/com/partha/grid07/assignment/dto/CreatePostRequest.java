package com.partha.grid07.assignment.dto;

import com.partha.grid07.assignment.entity.AuthorType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreatePostRequest(

        @NotBlank(message = "Content must not be blank")
        String content,

        @NotNull(message = "Author ID is Required")
        Long authorId,

        @NotNull(message = "Author Type is Required")
        AuthorType authorType
) {
}
