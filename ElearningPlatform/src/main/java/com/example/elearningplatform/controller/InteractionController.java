package com.example.elearningplatform.controller;

import com.example.elearningplatform.model.Comment;
import com.example.elearningplatform.model.Rating;
import com.example.elearningplatform.model.User;
import com.example.elearningplatform.model.Video;
import com.example.elearningplatform.service.InteractionService;
import com.example.elearningplatform.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class InteractionController {

    @Autowired
    private InteractionService interactionService;

    @Autowired
    private VideoService videoService;

    // Create Comment
    @PostMapping("/videos/{id}/comment")
    public String addComment(@PathVariable Long id, @RequestParam String text,
                             Authentication auth) {
        User user = (User) auth.getPrincipal();
        Video video = videoService.findById(id).orElseThrow();

        Comment comment = new Comment();
        comment.setText(text);
        comment.setVideo(video);
        comment.setUser(user);

        interactionService.addComment(comment);
        return "redirect:/stream/" + id;
    }

    // Update Comment - Only owner or admin
    @PostMapping("/comments/{id}/edit")
    public String editComment(@PathVariable Long id, @RequestParam String text,
                              Authentication auth) {
        User currentUser = (User) auth.getPrincipal();
        Comment comment = interactionService.getCommentById(id);

        // Check if user is the comment owner or admin
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!comment.getUser().getId().equals(currentUser.getId()) && !isAdmin) {
            return "redirect:/stream/" + comment.getVideo().getId() + "?error=unauthorized";
        }

        Comment updated = interactionService.updateComment(id, text);
        return "redirect:/stream/" + updated.getVideo().getId();
    }

    // Delete Comment - Only owner or admin
    @PostMapping("/comments/{id}/delete")
    public String deleteComment(@PathVariable Long id, Authentication auth) {
        User currentUser = (User) auth.getPrincipal();
        Comment comment = interactionService.getCommentById(id);
        Long videoId = comment.getVideo().getId();

        // Check if user is the comment owner or admin
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!comment.getUser().getId().equals(currentUser.getId()) && !isAdmin) {
            return "redirect:/stream/" + videoId + "?error=unauthorized";
        }

        interactionService.deleteComment(id);
        return "redirect:/stream/" + videoId;
    }

    // Add Like
    @PostMapping("/videos/{id}/like")
    public String addLike(@PathVariable Long id, Authentication auth) {
        User user = (User) auth.getPrincipal();
        Video video = videoService.findById(id).orElseThrow();
        interactionService.addLike(video, user);
        return "redirect:/stream/" + id;
    }

    // Remove Like
    @PostMapping("/videos/{id}/unlike")
    public String removeLike(@PathVariable Long id, Authentication auth) {
        User user = (User) auth.getPrincipal();
        interactionService.removeLike(id, user.getId());
        return "redirect:/stream/" + id;
    }

    // Add Rating
    @PostMapping("/videos/{id}/rate")
    public String addRating(@PathVariable Long id, @RequestParam int value,
                            Authentication auth) {
        User user = (User) auth.getPrincipal();
        Video video = videoService.findById(id).orElseThrow();

        Rating existingRating = interactionService.findRatingByVideoAndUser(id, user.getId());

        if (existingRating != null) {
            interactionService.updateRating(existingRating.getId(), value);
        } else {
            Rating rating = new Rating();
            rating.setValue(value);
            rating.setVideo(video);
            rating.setUser(user);
            interactionService.addRating(rating);
        }

        return "redirect:/stream/" + id;
    }
}