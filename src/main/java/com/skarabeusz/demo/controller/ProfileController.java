package com.skarabeusz.demo.controller;

import com.skarabeusz.demo.model.PlayerPosition;
import com.skarabeusz.demo.model.Specialization;
import com.skarabeusz.demo.model.User;
import com.skarabeusz.demo.model.TeamMember;
import com.skarabeusz.demo.model.TeamHistory;
import com.skarabeusz.demo.service.UserService;
import com.skarabeusz.demo.service.TeamService;
import com.skarabeusz.demo.repository.TeamHistoryRepository;
import com.skarabeusz.demo.util.Constants;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import java.util.List;

@Controller
public class ProfileController {
    
    private final UserService userService;
    private final TeamService teamService;
    private final TeamHistoryRepository teamHistoryRepository;
    
    public ProfileController(UserService userService, TeamService teamService, TeamHistoryRepository teamHistoryRepository) {
        this.userService = userService;
        this.teamService = teamService;
        this.teamHistoryRepository = teamHistoryRepository;
    }
    
    @GetMapping("profile")
    public String showProfile(HttpSession session, Model model) {
        // Check if user is logged in
        User loggedInUser = (User) session.getAttribute(Constants.SESSION_USER);
        
        if (loggedInUser == null) {
            // Redirect to login if not logged in
            return Constants.REDIRECT_LOGIN;
        }
        
        // Refresh user data from database to get latest info
        User user = userService.getUserById(loggedInUser.getId())
            .orElse(loggedInUser);
        
        // Get team membership
        Optional<TeamMember> membership = teamService.getUserTeamMembership(user);
        membership.ifPresent(m -> model.addAttribute("teamMembership", m));
        
        // Get team history
        List<TeamHistory> teamHistory = teamHistoryRepository.findByUserOrderByJoinedAtDesc(user);
        model.addAttribute("teamHistory", teamHistory);
        
        model.addAttribute("user", user);
        model.addAttribute("isOwnProfile", true);
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.VIEW_PROFILE);
        return Constants.VIEW_PROFILE;
    }
    
    @GetMapping("profile/{userId}")
    public String showUserProfile(@PathVariable Long userId, HttpSession session, Model model) {
        // Get the user to view
        User user = userService.getUserById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Get current logged in user (can be null for non-logged in users)
        User loggedInUser = (User) session.getAttribute(Constants.SESSION_USER);
        
        // Check if viewing own profile
        boolean isOwnProfile = loggedInUser != null && loggedInUser.getId().equals(userId);
        
        // Get team membership
        Optional<TeamMember> membership = teamService.getUserTeamMembership(user);
        membership.ifPresent(m -> model.addAttribute("teamMembership", m));
        
        // Get team history
        List<TeamHistory> teamHistory = teamHistoryRepository.findByUserOrderByJoinedAtDesc(user);
        model.addAttribute("teamHistory", teamHistory);
        
        model.addAttribute("user", user);
        model.addAttribute("isOwnProfile", isOwnProfile);
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.VIEW_PROFILE);
        return Constants.VIEW_PROFILE;
    }
    
    @GetMapping("profile/edit")
    public String showEditProfile(HttpSession session, Model model) {
        // Check if user is logged in
        User loggedInUser = (User) session.getAttribute(Constants.SESSION_USER);
        
        if (loggedInUser == null) {
            return Constants.REDIRECT_LOGIN;
        }
        
        // Refresh user data from database
        User user = userService.getUserById(loggedInUser.getId())
            .orElse(loggedInUser);
        
        model.addAttribute("user", user);
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.VIEW_PROFILE);
        return Constants.VIEW_EDIT_PROFILE;
    }
    
    @PostMapping("profile/edit")
    public String updateProfile(@RequestParam String inGameId,
                               @RequestParam(required = false) String position,
                               @RequestParam(required = false) String specialization,
                               @RequestParam(required = false) Integer shirtNumber,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        // Check if user is logged in
        User loggedInUser = (User) session.getAttribute(Constants.SESSION_USER);
        
        if (loggedInUser == null) {
            return Constants.REDIRECT_LOGIN;
        }
        
        try {
            // Get user from database
            User user = userService.getUserById(loggedInUser.getId())
                .orElseThrow(() -> new RuntimeException(Constants.MSG_USER_NOT_FOUND));
            
            // Update In-Game ID, Position, and Shirt Number
            user.setInGameId(inGameId);
            
            // Set position from enum
            if (position != null && !position.isEmpty()) {
                user.setPosition(PlayerPosition.valueOf(position));
            } else {
                user.setPosition(null);
            }
            
            // Set specialization from enum
            if (specialization != null && !specialization.isEmpty()) {
                user.setSpecialization(Specialization.valueOf(specialization));
            } else {
                user.setSpecialization(Specialization.NONE);
            }
            
            // Validate and set shirt number
            if (shirtNumber != null) {
                if (shirtNumber < Constants.MIN_SHIRT_NUMBER || shirtNumber > Constants.MAX_SHIRT_NUMBER) {
                    redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, 
                        "Shirt number must be between " + Constants.MIN_SHIRT_NUMBER + " and " + Constants.MAX_SHIRT_NUMBER);
                    return Constants.REDIRECT_PROFILE_EDIT;
                }
                user.setShirtNumber(shirtNumber);
            } else {
                user.setShirtNumber(Constants.DEFAULT_SHIRT_NUMBER);
            }
            
            // Save to database
            User updatedUser = userService.updateUser(user.getId(), user);
            
            // Update session with new data
            session.setAttribute(Constants.SESSION_USER, updatedUser);
            
            redirectAttributes.addFlashAttribute(Constants.FLASH_SUCCESS_MESSAGE, 
                "Profile updated successfully!");
            return Constants.REDIRECT_PROFILE;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, 
                "Failed to update profile: " + e.getMessage());
            return Constants.REDIRECT_PROFILE_EDIT;
        }
    }
    
    @PostMapping("profile/change-password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        // Check if user is logged in
        User loggedInUser = (User) session.getAttribute(Constants.SESSION_USER);
        
        if (loggedInUser == null) {
            return Constants.REDIRECT_LOGIN;
        }
        
        try {
            // Get user from database
            User user = userService.getUserById(loggedInUser.getId())
                .orElseThrow(() -> new RuntimeException(Constants.MSG_USER_NOT_FOUND));
            
            // Verify current password
            if (!user.getPassword().equals(currentPassword)) {
                redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, 
                    "Current password is incorrect");
                return Constants.REDIRECT_PROFILE_EDIT;
            }
            
            // Update password
            user.setPassword(newPassword);
            userService.updateUser(user.getId(), user);
            
            redirectAttributes.addFlashAttribute(Constants.FLASH_SUCCESS_MESSAGE, 
                "Password changed successfully!");
            return Constants.REDIRECT_PROFILE;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, 
                "Failed to change password: " + e.getMessage());
            return Constants.REDIRECT_PROFILE_EDIT;
        }
    }
}
