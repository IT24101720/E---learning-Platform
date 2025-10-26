package com.example.elearningplatform.repository;

import com.example.elearningplatform.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByVideoId(Long videoId);

    // For deleting user interactions
    List<Comment> findAllByUserId(Long userId);

    // For deleting video interactions
    List<Comment> findAllByVideoId(Long videoId);
}

