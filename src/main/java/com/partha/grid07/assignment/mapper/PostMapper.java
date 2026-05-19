package com.partha.grid07.assignment.mapper;

import com.partha.grid07.assignment.dto.CreatePostRequest;
import com.partha.grid07.assignment.dto.PostResponse;
import com.partha.grid07.assignment.entity.Post;

public class PostMapper {

    public static Post toEntity(CreatePostRequest createPostRequest) {

        Post post = new Post();
        post.setAuthorId(createPostRequest.authorId());
        post.setAuthorType(createPostRequest.authorType());
        post.setContent(createPostRequest.content());

        return post;
    }

    public static PostResponse toResponse(Post post) {
        return new PostResponse(
                post.getId(),
                post.getAuthorId(),
                post.getAuthorType().name(),
                post.getContent(),
                post.getCreatedAt()
        );
    }
}
