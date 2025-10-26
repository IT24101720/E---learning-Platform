package com.example.elearningplatform.controller;

import com.example.elearningplatform.model.User;
import com.example.elearningplatform.service.NotificationService;
import com.example.elearningplatform.service.UserService;
import com.example.elearningplatform.service.VideoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private VideoService videoService;

    @Autowired
    private NotificationService notificationService;

    @ModelAttribute
    public void addUnreadCount(Model model, Authentication auth) {
        if (auth != null && auth.isAuthenticated() &&
                !"anonymousUser".equals(auth.getPrincipal().toString())) {
            User user = (User) auth.getPrincipal();
            model.addAttribute("unreadCount",
                    notificationService.getUnreadCount(user.getId()));
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("videos", videoService.getAllVideos());

        if (!model.containsAttribute("newUser")) {
            model.addAttribute("newUser", new User());
        }
        return "admin-dashboard";
    }

    @PostMapping("/users/add")
    public String addUser(@Valid @ModelAttribute("newUser") User user,
                          BindingResult result,
                          Model model) {

        if (result.hasErrors()) {
            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("videos", videoService.getAllVideos());
            return "admin-dashboard";
        }

        // Check for duplicate username or email
        if (userService.existsByUsername(user.getUsername())) {
            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("videos", videoService.getAllVideos());
            model.addAttribute("newUser", user);
            model.addAttribute("duplicateError", "Username already exists");
            return "admin-dashboard";
        }

        if (userService.existsByEmail(user.getEmail())) {
            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("videos", videoService.getAllVideos());
            model.addAttribute("newUser", user);
            model.addAttribute("duplicateError", "Email already registered");
            return "admin-dashboard";
        }

        userService.register(user);
        return "redirect:/admin/dashboard?success=user_created";
    }

    // NEW: Update user role
    @PostMapping("/users/{id}/update-role")
    public String updateUserRole(@PathVariable Long id,
                                 @RequestParam String role) {
        try {
            User user = userService.findById(id)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Validate role
            if (!role.equals("STUDENT") && !role.equals("INSTRUCTOR") && !role.equals("ADMIN")) {
                return "redirect:/admin/dashboard?error=invalid_role";
            }

            user.setRole(role);
            userService.updateProfile(id, user);

            return "redirect:/admin/dashboard?success=role_updated";
        } catch (Exception e) {
            return "redirect:/admin/dashboard?error=role_update_failed";
        }
    }

    @PostMapping("/users/{id}/update")
    public String updateUser(@PathVariable Long id,
                             @ModelAttribute User user,
                             BindingResult result) {
        if (result.hasErrors()) {
            return "redirect:/admin/dashboard?error=update_failed";
        }

        try {
            userService.updateProfile(id, user);
        } catch (Exception e) {
            return "redirect:/admin/dashboard?error=user_not_found";
        }

        return "redirect:/admin/dashboard?success=user_updated";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id) {
        try {
            userService.deleteAccount(id);
        } catch (Exception e) {
            return "redirect:/admin/dashboard?error=user_delete_failed";
        }

        return "redirect:/admin/dashboard?success=user_deleted";
    }

    @PostMapping("/videos/{id}/delete")
    public String deleteVideoAdmin(@PathVariable Long id) {
        try {
            videoService.deleteVideo(id);
        } catch (Exception e) {
            return "redirect:/admin/dashboard?error=video_delete_failed";
        }

        return "redirect:/admin/dashboard?success=video_deleted";
    }

    @GetMapping("/users/{id}/edit")
    public String editUserProfile(@PathVariable Long id, Model model) {
        User user = userService.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("user", user);
        return "admin-edit-user";
    }
}
