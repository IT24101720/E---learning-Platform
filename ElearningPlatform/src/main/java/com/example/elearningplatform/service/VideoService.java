package com.example.elearningplatform.service;

import com.example.elearningplatform.model.Video;
import com.example.elearningplatform.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class VideoService {

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private InteractionService interactionService;

    @Autowired
    private NotificationService notificationService;

    // Upload video and save file physically
    public void uploadVideo(Video video, MultipartFile file) {
        // Sanitize and prefix filename to avoid collisions
        String filename = System.currentTimeMillis() + "_" +
                StringUtils.cleanPath(file.getOriginalFilename())
                        .replaceAll("\\s+", "_");

        // Save file to C:/uploads/
        File uploadDir = new File("C:/uploads/");
        if (!uploadDir.exists()) uploadDir.mkdirs();

        try {
            File destination = new File(uploadDir, filename);
            file.transferTo(destination);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save video file", e);
        }

        // Set accessible path for browser
        video.setFilePath("/uploads/" + filename);
        Video savedVideo = videoRepository.save(video);

        // Notify all users about new video
        notificationService.notifyAllUsersAboutNewVideo(savedVideo);
    }

    public List<Video> getAllVideos() {
        return videoRepository.findAll();
    }

    public Optional<Video> findById(Long id) {
        return videoRepository.findById(id);
    }

    public void updateVideo(Long id, Video updatedVideo) {
        Video video = videoRepository.findById(id).orElseThrow();
        video.setTitle(updatedVideo.getTitle());
        video.setDescription(updatedVideo.getDescription());
        video.setTags(updatedVideo.getTags());
        videoRepository.save(video);
    }

    public void deleteVideo(Long id) {
        interactionService.deleteAllInteractionsByVideo(id);
        videoRepository.deleteById(id);
    }

    public void deleteAllVideosByUploader(Long uploaderId) {
        List<Video> videos = videoRepository.findAllByUploaderId(uploaderId);
        for (Video video : videos) {
            interactionService.deleteAllInteractionsByVideo(video.getId());
            videoRepository.delete(video);
        }
    }

    public List<Video> searchVideos(String query) {
        return videoRepository.findByTitleContainingIgnoreCase(query);
    }
}