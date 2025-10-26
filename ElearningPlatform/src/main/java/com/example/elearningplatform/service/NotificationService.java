package com.example.elearningplatform.service;

import com.example.elearningplatform.model.Notification;
import com.example.elearningplatform.model.User;
import com.example.elearningplatform.model.Video;
import com.example.elearningplatform.repository.NotificationRepository;
import com.example.elearningplatform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    // Create notification for new video upload
    public void notifyAllUsersAboutNewVideo(Video video) {
        List<User> allUsers = userRepository.findAll();

        for (User user : allUsers) {
            // Don't notify the uploader
            if (!user.getId().equals(video.getUploader().getId())) {
                Notification notification = new Notification();
                notification.setUser(user);
                notification.setVideo(video);
                notification.setMessage("New video uploaded: " + video.getTitle() +
                        " by " + video.getUploader().getUsername());
                notificationRepository.save(notification);
            }
        }
    }

    // Get all notifications for a user
    public List<Notification> getNotificationsForUser(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // Get unread notifications for a user
    public List<Notification> getUnreadNotificationsForUser(Long userId) {
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
    }

    // Get unread count
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    // Mark notification as read
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    // Mark all as read
    public void markAllAsRead(Long userId) {
        List<Notification> notifications = notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
        for (Notification notification : notifications) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }
    }

    // Delete notification
    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }

    // Delete all notifications for a user
    public void deleteAllNotificationsByUser(Long userId) {
        List<Notification> notifications = notificationRepository.findAllByUserId(userId);
        notificationRepository.deleteAll(notifications);
    }
}
