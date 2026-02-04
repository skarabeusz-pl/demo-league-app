package com.skarabeusz.demo.controller;

import com.skarabeusz.demo.model.User;
import com.skarabeusz.demo.model.UserRole;
import com.skarabeusz.demo.service.UserService;
import com.skarabeusz.demo.service.TeamService;
import com.skarabeusz.demo.service.CompetitionService;
import com.skarabeusz.demo.util.Constants;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    private final UserService userService;
    private final TeamService teamService;
    private final CompetitionService competitionService;
    
    public AdminController(UserService userService, TeamService teamService, CompetitionService competitionService) {
        this.userService = userService;
        this.teamService = teamService;
        this.competitionService = competitionService;
    }
    
    // Check if user is admin
    private boolean isAdmin(HttpSession session) {
        User loggedInUser = (User) session.getAttribute(Constants.SESSION_USER);
        if (loggedInUser == null) {
            return false;
        }
        // Refresh user from database to get latest role
        User user = userService.getUserById(loggedInUser.getId()).orElse(null);
        return user != null && user.getRole() == UserRole.ADMIN;
    }
    
    @GetMapping("")
    public String adminDashboard(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, Constants.MSG_ACCESS_DENIED_ADMIN);
            return Constants.REDIRECT_MAIN;
        }
        
        // Get statistics
        model.addAttribute("totalUsers", userService.getAllUsers().size());
        model.addAttribute("totalTeams", teamService.getAllTeams().size());
        model.addAttribute("totalCompetitions", competitionService.getAllCompetitions().size());
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.ATTR_ADMIN_PAGE);
        
        return Constants.VIEW_ADMIN_DASHBOARD;
    }
    
    // ========== USER MANAGEMENT ==========
    
    @GetMapping("/users")
    public String manageUsers(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, Constants.MSG_ACCESS_DENIED_ADMIN);
            return Constants.REDIRECT_MAIN;
        }
        
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.ATTR_ADMIN_PAGE);
        return Constants.VIEW_ADMIN_USERS;
    }
    
    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, Constants.MSG_ACCESS_DENIED);
            return Constants.REDIRECT_MAIN;
        }
        
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute(Constants.FLASH_SUCCESS_MESSAGE, "User deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, "Failed to delete user: " + e.getMessage());
        }
        
        return Constants.REDIRECT_ADMIN_USERS;
    }
    
    @PostMapping("/users/{id}/role")
    public String updateUserRole(@PathVariable Long id, @RequestParam String role, 
                                 HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, Constants.MSG_ACCESS_DENIED);
            return Constants.REDIRECT_MAIN;
        }
        
        try {
            User user = userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException(Constants.MSG_USER_NOT_FOUND));
            user.setRole(UserRole.valueOf(role));
            userService.updateUser(id, user);
            redirectAttributes.addFlashAttribute(Constants.FLASH_SUCCESS_MESSAGE, "User role updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, "Failed to update role: " + e.getMessage());
        }
        
        return Constants.REDIRECT_ADMIN_USERS;
    }
    
    @GetMapping("/users/{id}")
    public String userDetail(@PathVariable Long id, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, Constants.MSG_ACCESS_DENIED);
            return Constants.REDIRECT_MAIN;
        }
        
        User user = userService.getUserById(id)
            .orElseThrow(() -> new RuntimeException(Constants.MSG_USER_NOT_FOUND));
        
        model.addAttribute("user", user);
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.ATTR_ADMIN_PAGE);
        return Constants.VIEW_ADMIN_USER_DETAIL;
    }
    
    @PostMapping("/users/{id}/update-profile")
    public String updateUserProfile(@PathVariable Long id, 
                                    @RequestParam String login,
                                    @RequestParam String email,
                                    @RequestParam(required = false) String inGameId,
                                    HttpSession session, 
                                    RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, Constants.MSG_ACCESS_DENIED);
            return Constants.REDIRECT_MAIN;
        }
        
        try {
            User user = userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException(Constants.MSG_USER_NOT_FOUND));
            user.setLogin(login);
            user.setEmail(email);
            user.setInGameId(inGameId);
            userService.updateUser(id, user);
            redirectAttributes.addFlashAttribute(Constants.FLASH_SUCCESS_MESSAGE, "User profile updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, "Failed to update profile: " + e.getMessage());
        }
        
        return Constants.REDIRECT_ADMIN_USER_DETAIL + id;
    }
    
    @PostMapping("/users/{id}/update-password")
    public String updateUserPassword(@PathVariable Long id, 
                                     @RequestParam String newPassword,
                                     HttpSession session, 
                                     RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, Constants.MSG_ACCESS_DENIED);
            return Constants.REDIRECT_MAIN;
        }
        
        try {
            User user = userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException(Constants.MSG_USER_NOT_FOUND));
            user.setPassword(newPassword);
            userService.updateUser(id, user);
            redirectAttributes.addFlashAttribute(Constants.FLASH_SUCCESS_MESSAGE, "Password updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, "Failed to update password: " + e.getMessage());
        }
        
        return Constants.REDIRECT_ADMIN_USER_DETAIL + id;
    }
}
