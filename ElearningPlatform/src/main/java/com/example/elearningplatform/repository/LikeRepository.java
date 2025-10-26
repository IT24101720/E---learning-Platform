package com.example.elearningplatform.repository;

import com.example.elearningplatform.model.Like;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LikeRepository extends JpaRepository<Like, Long> {
    Like findByVideoIdAndUserId(Long videoId, Long userId);
    long countByVideoId(Long videoId);

    // For deleting user interactions
    List<Like> findAllByUserId(Long userId);

    // For deleting video interactions
    List<Like> findAllByVideoId(Long videoId);
}
