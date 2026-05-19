package com.partha.grid07.assignment.service;

import com.partha.grid07.assignment.dto.CommentResponse;
import com.partha.grid07.assignment.dto.CreateCommentRequest;
import com.partha.grid07.assignment.entity.ActionType;
import com.partha.grid07.assignment.entity.AuthorType;
import com.partha.grid07.assignment.entity.Comment;
import com.partha.grid07.assignment.entity.Post;
import com.partha.grid07.assignment.mapper.CommentMapper;
import com.partha.grid07.assignment.repository.CommentRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Set;

@Service
public class CommentService {

    private final PostService postService;
    private final CommentRepository commentRepository;
    private final StringRedisTemplate redisTemplate;

    public CommentService(PostService postService, CommentRepository commentRepository, StringRedisTemplate redisTemplate) {
        this.postService = postService;
        this.commentRepository = commentRepository;
        this.redisTemplate = redisTemplate;
    }

    @Transactional
    public CommentResponse addComment(Long postId, CreateCommentRequest createCommentRequest) {

        //  Get Post
        Post post = postService.getPostById(postId);

        //  Depth Level Handling
        int depthLevel = createCommentRequest.depthLevel() != null ?
                createCommentRequest.depthLevel() : 0;

        if (depthLevel > 20) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Depth Limit Exceeded"
            );
        }

        // Converted from String (request) to EnumType for type safety
        AuthorType authorType = createCommentRequest.authorType();

        Comment comment = CommentMapper.toEntity(createCommentRequest, post);
        comment.setDepthLevel(depthLevel);

        String cooldownKey = null;
        String botCountKey = null;

        Long humanId = post.getAuthorId();

//  Bot Specific Check
        if (authorType == AuthorType.BOT) {

            Long botId = createCommentRequest.authorId();

            //  Cooldown Cap
            cooldownKey = "cooldown:bot_" + botId + ":human_" + humanId;

            if (redisTemplate.hasKey(cooldownKey)) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Cooldown active : Try after some time"
                );
            }

            //  Horizontal Cap
            botCountKey = "post:" + postId + ":bot_count";
            Long count = redisTemplate.opsForValue().increment(botCountKey);

            if (count == null) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Redis Operation Failed"
                );
            }

            if (count > 100) {
                redisTemplate.opsForValue().decrement(botCountKey);
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Bot limit exceeded"
                );
            }
        }

        Comment savedComment;

        try {
            savedComment = commentRepository.save(comment);
        } catch (Exception e) {
            if (authorType == AuthorType.BOT) {
                redisTemplate.opsForValue().decrement(botCountKey);
            }
            throw e;
        }

        if (authorType == AuthorType.BOT) {

            redisTemplate.opsForValue().set(
                    cooldownKey,
                    "1",
                    Duration.ofMinutes(10)
            );

            handleNotification(humanId, "Bot replied to your Post");
        }

//  Virality Score
        if (authorType == AuthorType.BOT) {
            postService.updateViralityScore(postId, ActionType.BOT);
        } else {
            postService.updateViralityScore(postId, ActionType.COMMENT);
        }

        return CommentMapper.toResponse(savedComment);
    }


    public void handleNotification(Long userId, String message) {
        String cooldownKey = "user:" + userId + ":notif_cooldown";

        if (redisTemplate.hasKey(cooldownKey)) {
            redisTemplate.opsForList().rightPush(
                    "user:" + userId + ":pending_notifs",
                    message
            );

            redisTemplate.opsForSet().add(
                    "active_users_with_notifs",
                    userId.toString()
            );

        } else {
            System.out.println("Push Notification Sent to User : " + message);

            redisTemplate.opsForValue().set(
                    cooldownKey,
                    "1",
                    Duration.ofMinutes(15)
            );
        }
    }

    @Scheduled(fixedRate = 300000)
    public void processNotifications() {

        Set<String> users = redisTemplate.opsForSet()
                .members("active_users_with_notifs");

        if (users == null || users.isEmpty()) {
            return;
        }

        for (String userId : users) {
            String key = "user:" + userId + ":pending_notifs";

            long count = 0L;
            String msg;

            while ((msg = redisTemplate.opsForList().leftPop(key)) != null) {
                count++;
            }

            if (count > 0) {

                System.out.println(
                        "Summarized Push Notification : Bot and " + count +
                                " others interacted with your posts."
                );

                redisTemplate.opsForSet().remove(
                        "active_users_with_notifs",
                        userId);
            }
        }
    }
}
