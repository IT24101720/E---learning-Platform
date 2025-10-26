package com.example.elearningplatform.repository;

import com.example.elearningplatform.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    Rating findByVideoIdAndUserId(Long videoId, Long userId);
    List<Rating> findByVideoId(Long videoId);

    // For deleting user interactions
    List<Rating> findAllByUserId(Long userId);

    // For deleting video interactions
    List<Rating> findAllByVideoId(Long videoId);
}
