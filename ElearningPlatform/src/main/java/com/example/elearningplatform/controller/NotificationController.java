package com.example.elearningplatform.controller;

import com.example.elearningplatform.model.User;
import com.example.elearningplatform.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    // View all notifications
    @GetMapping
    public String viewNotifications(Model model, Authentication auth) {
        User user = (User) auth.getPrincipal();
        model.addAttribute("notifications",
                notificationService.getNotificationsForUser(user.getId()));
        model.addAttribute("unreadCount",
                notificationService.getUnreadCount(user.getId()));
        return "notifications";
    }

    // Mark notification as read
    @PostMapping("/{id}/read")
    public String markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return "redirect:/notifications";
    }

    // Mark all as read
    @PostMapping("/read-all")
    public String markAllAsRead(Authentication auth) {
        User user = (User) auth.getPrincipal();
        notificationService.markAllAsRead(user.getId());
        return "redirect:/notifications";
    }

    // Delete notification
    @PostMapping("/{id}/delete")
    public String deleteNotification(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return "redirect:/notifications";
    }
}
