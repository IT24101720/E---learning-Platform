package com.example.elearningplatform.service;

import com.example.elearningplatform.model.Comment;
import com.example.elearningplatform.model.Like;
import com.example.elearningplatform.model.Rating;
import com.example.elearningplatform.model.Video;
import com.example.elearningplatform.repository.CommentRepository;
import com.example.elearningplatform.repository.LikeRepository;
import com.example.elearningplatform.repository.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InteractionService {

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private CommentRepository commentRepository;

    // --- Likes ---
    public void addLike(Video video, com.example.elearningplatform.model.User user) {
        Like existing = likeRepository.findByVideoIdAndUserId(video.getId(), user.getId());
        if (existing == null) {
            Like like = new Like();
            like.setVideo(video);
            like.setUser(user);
            likeRepository.save(like);
        }
    }

    public void removeLike(Long videoId, Long userId) {
        Like like = likeRepository.findByVideoIdAndUserId(videoId, userId);
        if (like != null) {
            likeRepository.delete(like);
        }
    }

    public long getLikeCountByVideo(Long videoId) {
        return likeRepository.countByVideoId(videoId);
    }

    public void deleteAllLikesByUser(Long userId) {
        List<Like> likes = likeRepository.findAllByUserId(userId);
        likeRepository.deleteAll(likes);
    }

    public void deleteAllLikesByVideo(Long videoId) {
        List<Like> likes = likeRepository.findAllByVideoId(videoId);
        likeRepository.deleteAll(likes);
    }

    // --- Ratings ---
    public void addRating(Rating rating) {
        ratingRepository.save(rating);
    }

    public void updateRating(Long id, int value) {
        Rating rating = ratingRepository.findById(id).orElseThrow();
        rating.setValue(value);
        ratingRepository.save(rating);
    }

    public Rating findRatingByVideoAndUser(Long videoId, Long userId) {
        return ratingRepository.findByVideoIdAndUserId(videoId, userId);
    }

    public double getAverageRatingByVideo(Long videoId) {
        List<Rating> ratings = ratingRepository.findByVideoId(videoId);
        return ratings.isEmpty() ? 0 : ratings.stream().mapToInt(Rating::getValue).average().orElse(0);
    }

    public void deleteAllRatingsByUser(Long userId) {
        List<Rating> ratings = ratingRepository.findAllByUserId(userId);
        ratingRepository.deleteAll(ratings);
    }

    public void deleteAllRatingsByVideo(Long videoId) {
        List<Rating> ratings = ratingRepository.findAllByVideoId(videoId);
        ratingRepository.deleteAll(ratings);
    }

    // --- Comments ---
    public void addComment(Comment comment) {
        commentRepository.save(comment);
    }

    public Comment updateComment(Long id, String text) {
        Comment comment = commentRepository.findById(id).orElseThrow();
        comment.setText(text);
        return commentRepository.save(comment);
    }

    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }

    public Comment getCommentById(Long id) {
        return commentRepository.findById(id).orElseThrow();
    }

    public List<Comment> getCommentsByVideo(Long videoId) {
        return commentRepository.findByVideoId(videoId);
    }

    public void deleteAllCommentsByUser(Long userId) {
        List<Comment> comments = commentRepository.findAllByUserId(userId);
        commentRepository.deleteAll(comments);
    }

    public void deleteAllCommentsByVideo(Long videoId) {
        List<Comment> comments = commentRepository.findAllByVideoId(videoId);
        commentRepository.deleteAll(comments);
    }

    // --- Delete all interactions for a user ---
    public void deleteAllInteractionsByUser(Long userId) {
        deleteAllLikesByUser(userId);
        deleteAllRatingsByUser(userId);
        deleteAllCommentsByUser(userId);
    }

    // --- Delete all interactions for a video ---
    public void deleteAllInteractionsByVideo(Long videoId) {
        deleteAllLikesByVideo(videoId);
        deleteAllRatingsByVideo(videoId);
        deleteAllCommentsByVideo(videoId);
    }
}
