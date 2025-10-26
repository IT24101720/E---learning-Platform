package com.example.elearningplatform.controller;

import com.example.elearningplatform.model.User;
import com.example.elearningplatform.service.NotificationService;
import com.example.elearningplatform.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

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

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    // UPDATED: Register user - always sets role to STUDENT
    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user,
                               BindingResult result,
                               Model model) {
        if (result.hasErrors()) {
            return "register";
        }

        // Check for duplicate username or email
        if (userService.existsByUsername(user.getUsername())) {
            model.addAttribute("error", "Username already exists");
            return "register";
        }

        if (userService.existsByEmail(user.getEmail())) {
            model.addAttribute("error", "Email already registered");
            return "register";
        }

        // Force role to STUDENT for all public registrations
        user.setRole("STUDENT");
        userService.saveUser(user);
        return "redirect:/login?registered";
    }

    @GetMapping("/profile")
    public String viewProfile(Model model, Authentication authentication) {
        String username = authentication.getName();
        User user = (User) userService.loadUserByUsername(username);
        model.addAttribute("user", user);
        return "profile";
    }

    // UPDATED: Update profile with username validation
    @PostMapping("/profile/update")
    public String updateProfile(@Valid @ModelAttribute("user") User updatedUser,
                                BindingResult result,
                                Authentication authentication,
                                Model model) {

        String loggedInUsername = authentication.getName();
        User currentUser = (User) userService.loadUserByUsername(loggedInUsername);

        // Check if user is admin
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        // Authorization check
        if (!currentUser.getId().equals(updatedUser.getId()) && !isAdmin) {
            model.addAttribute("error", "You cannot update another user's profile!");
            model.addAttribute("user", currentUser);
            return "profile";
        }

        // Validate username
        if (result.hasFieldErrors("username")) {
            model.addAttribute("user", updatedUser);
            return "profile";
        }

        // Check if username is being changed and if it already exists
        if (!currentUser.getUsername().equals(updatedUser.getUsername())) {
            if (userService.existsByUsername(updatedUser.getUsername())) {
                model.addAttribute("error", "Username already exists");
                model.addAttribute("user", updatedUser);
                return "profile";
            }
        }

        // Check if email is being changed and if it already exists
        if (!currentUser.getEmail().equals(updatedUser.getEmail())) {
            if (userService.existsByEmail(updatedUser.getEmail())) {
                model.addAttribute("error", "Email already registered");
                model.addAttribute("user", updatedUser);
                return "profile";
            }
        }

        // Validate email
        if (result.hasFieldErrors("email")) {
            model.addAttribute("user", updatedUser);
            return "profile";
        }

        // Validate password if provided
        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isBlank()) {
            if (result.hasFieldErrors("password")) {
                model.addAttribute("user", updatedUser);
                return "profile";
            }
        }

        userService.updateProfile(updatedUser.getId(), updatedUser);

        // If username changed, logout and redirect to login
        if (!currentUser.getUsername().equals(updatedUser.getUsername())) {
            return "redirect:/perform-logout?usernameChanged";
        }

        return "redirect:/profile?success";
    }

    @PostMapping("/profile/delete")
    public String deleteAccount(@RequestParam Long id,
                                Authentication authentication,
                                HttpServletRequest request,
                                HttpServletResponse response) {

        String loggedInUsername = authentication.getName();
        User currentUser = (User) userService.loadUserByUsername(loggedInUsername);

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!currentUser.getId().equals(id) && !isAdmin) {
            throw new RuntimeException("You cannot delete another user's account!");
        }

        userService.deleteAccount(id);

        if (currentUser.getId().equals(id)) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
            return "redirect:/login?logout";
        }

        return "redirect:/admin/dashboard";
    }
}