package com.partha.grid07.assignment.service;

import com.partha.grid07.assignment.dto.CreatePostRequest;
import com.partha.grid07.assignment.dto.LikeResponse;
import com.partha.grid07.assignment.dto.PostResponse;
import com.partha.grid07.assignment.entity.ActionType;
import com.partha.grid07.assignment.entity.Post;
import com.partha.grid07.assignment.mapper.PostMapper;
import com.partha.grid07.assignment.repository.PostRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final StringRedisTemplate redisTemplate;

    public PostService(PostRepository postRepository, StringRedisTemplate redisTemplate) {
        this.postRepository = postRepository;
        this.redisTemplate = redisTemplate;
    }
    

    public PostResponse createPost(CreatePostRequest createPostRequest) {
        Post post = PostMapper.toEntity(createPostRequest);
        Post savedPost = postRepository.save(post);
        return PostMapper.toResponse(savedPost);
    }

    public Post getPostById(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Post not found"));
    }

    public LikeResponse likePost(Long postId) {

//      Validate post exists
        getPostById(postId);

//      Redis(updated & fast) logic
        String key = "post:" + postId + ":likes";
        Long count = redisTemplate.opsForValue().increment(key);

        if (count == null) {
            throw new RuntimeException("Redis increment failed");
        }

//      Virality Update
        updateViralityScore(postId, ActionType.LIKE);

        return new LikeResponse(postId, count.intValue());

    }


    public void updateViralityScore(Long postId, ActionType type) {
        String key = "post:" + postId + ":virality_score";

        int score = switch (type) {
            case LIKE -> 20;
            case COMMENT -> 50;
            case BOT -> 1;
        };


        Long updated = redisTemplate.opsForValue().increment(key, score);

        if (updated == null) {
            throw new RuntimeException("Virality score update failed");
        }

    }

    public Long getViralityScore(Long postId) {
        String val = redisTemplate.opsForValue()
                .get("post:" + postId + ":virality_score");
        return val == null ? 0L : Long.parseLong(val);
    }
}
