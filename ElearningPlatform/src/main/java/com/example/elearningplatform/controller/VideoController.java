package com.example.elearningplatform.controller;

import com.example.elearningplatform.model.User;
import com.example.elearningplatform.model.Video;
import com.example.elearningplatform.service.InteractionService;
import com.example.elearningplatform.service.NotificationService;
import com.example.elearningplatform.service.VideoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Controller
public class VideoController {

    @Autowired
    private VideoService videoService;

    @Autowired
    private InteractionService interactionService;

    @Autowired
    private NotificationService notificationService;

    // Add unread notification count to all pages
    @ModelAttribute
    public void addUnreadCount(Model model, Authentication auth) {
        if (auth != null && auth.isAuthenticated() &&
                !"anonymousUser".equals(auth.getPrincipal().toString())) {
            User user = (User) auth.getPrincipal();
            model.addAttribute("unreadCount",
                    notificationService.getUnreadCount(user.getId()));
        }
    }

    // Video upload form
    @GetMapping("/upload")
    public String showUploadForm(Model model) {
        model.addAttribute("video", new Video());
        return "upload";
    }

    // Upload video
    @PostMapping("/upload")
    public String upload(@Valid @ModelAttribute Video video, BindingResult result,
                         @RequestParam("file") MultipartFile file, Authentication auth) {
        if (result.hasErrors()) return "upload";

        User user = (User) auth.getPrincipal();
        video.setUploader(user);
        videoService.uploadVideo(video, file);
        return "redirect:/browse?success=uploaded";
    }

    // Delete video
    @PostMapping("/videos/{id}/delete")
    public String deleteVideo(@PathVariable Long id, Authentication auth) {
        User currentUser = (User) auth.getPrincipal();
        Video video = videoService.findById(id).orElseThrow();

        if (!video.getUploader().getId().equals(currentUser.getId()) &&
                !auth.getAuthorities().toString().contains("ROLE_ADMIN")) {
            return "redirect:/browse?error=unauthorized";
        }

        videoService.deleteVideo(id);
        return "redirect:/browse";
    }

    // Browse videos
    @GetMapping("/browse")
    public String browse(@RequestParam(required = false) String query, Model model) {
        List<Video> videos = (query == null || query.isEmpty())
                ? videoService.getAllVideos()
                : videoService.searchVideos(query);
        model.addAttribute("videos", videos);
        return "browse";
    }

    // Stream video
    @GetMapping("/stream/{id}")
    public String stream(@PathVariable Long id, Model model) {
        Video video = videoService.findById(id).orElseThrow();
        model.addAttribute("video", video);
        model.addAttribute("comments", interactionService.getCommentsByVideo(id));
        model.addAttribute("likeCount", interactionService.getLikeCountByVideo(id));
        model.addAttribute("averageRating", interactionService.getAverageRatingByVideo(id));
        return "stream";
    }
}