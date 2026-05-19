package com.partha.grid07.assignment.repository;

import com.partha.grid07.assignment.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
}
