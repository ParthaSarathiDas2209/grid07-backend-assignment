package com.partha.grid07.assignment.controller;

import com.partha.grid07.assignment.dto.*;
import com.partha.grid07.assignment.service.CommentService;
import com.partha.grid07.assignment.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final CommentService commentService;

    public PostController(PostService postService, CommentService commentService) {
        this.postService = postService;
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<PostResponse> createPost(@Valid @RequestBody CreatePostRequest createPostRequest) {
        return ResponseEntity.ok(postService.createPost(createPostRequest));
    }

    //    Post /api/posts/{postId}/comments
    @PostMapping("/{postId}/comments")
    public CommentResponse addComment(@PathVariable Long postId,
                                      @Valid @RequestBody CreateCommentRequest createCommentRequest) {

        return commentService.addComment(postId, createCommentRequest);
    }


    //    POST /api/posts/{postId}/Like
    @PostMapping("/{postId}/like")
    public LikeResponse likePost(@PathVariable Long postId) {
        return postService.likePost(postId);
    }

    @GetMapping("/{postId}/score")
    public Long getScore(@PathVariable Long postId) {
        return postService.getViralityScore(postId);
    }
}
