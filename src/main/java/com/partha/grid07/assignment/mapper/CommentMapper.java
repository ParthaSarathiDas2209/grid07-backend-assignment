package com.partha.grid07.assignment.mapper;

import com.partha.grid07.assignment.dto.CommentResponse;
import com.partha.grid07.assignment.dto.CreateCommentRequest;
import com.partha.grid07.assignment.entity.Comment;
import com.partha.grid07.assignment.entity.Post;

public class CommentMapper {

    public static Comment toEntity(CreateCommentRequest createCommentRequest, Post post) {

        Comment comment = new Comment();

        comment.setAuthorId(createCommentRequest.authorId());
        comment.setAuthorType(createCommentRequest.authorType());
        comment.setContent(createCommentRequest.content());
        comment.setPost(post);

        return comment;
    }

    public static CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getAuthorId(),
                comment.getAuthorType().name(), // Converted EnumType to String for API response serialization
                comment.getContent(),
                comment.getDepthLevel(),
                comment.getCreatedAt()
        );
    }
}
