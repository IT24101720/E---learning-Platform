package com.example.elearningplatform.controller;

import com.example.elearningplatform.model.User;
import com.example.elearningplatform.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class HomeController {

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

    @GetMapping("/")
    public String home() {
        return "redirect:/browse";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
}