package com.skarabeusz.demo.controller;

import com.skarabeusz.demo.model.User;
import com.skarabeusz.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
public class ProfileController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("profile")
    public String showProfile(HttpSession session, Model model) {
        // Check if user is logged in
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        
        if (loggedInUser == null) {
            // Redirect to login if not logged in
            return "redirect:/login";
        }
        
        // Refresh user data from database to get latest info
        User user = userService.getUserById(loggedInUser.getId())
            .orElse(loggedInUser);
        
        model.addAttribute("user", user);
        model.addAttribute("activePage", "profile");
        return "profile";
    }
    
    @GetMapping("profile/edit")
    public String showEditProfile(HttpSession session, Model model) {
        // Check if user is logged in
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        
        // Refresh user data from database
        User user = userService.getUserById(loggedInUser.getId())
            .orElse(loggedInUser);
        
        model.addAttribute("user", user);
        model.addAttribute("activePage", "profile");
        return "edit-profile";
    }
    
    @PostMapping("profile/edit")
    public String updateProfile(@RequestParam String inGameId,
                               @RequestParam String position,
                               @RequestParam(required = false) Integer shirtNumber,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        // Check if user is logged in
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        
        try {
            // Get user from database
            User user = userService.getUserById(loggedInUser.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Update In-Game ID, Position, and Shirt Number
            user.setInGameId(inGameId);
            user.setPosition(position);
            
            // Validate and set shirt number
            if (shirtNumber != null) {
                if (shirtNumber < 1 || shirtNumber > 99) {
                    redirectAttributes.addFlashAttribute("errorMessage", 
                        "Shirt number must be between 1 and 99");
                    return "redirect:/profile/edit";
                }
                user.setShirtNumber(shirtNumber);
            } else {
                user.setShirtNumber(0);  // Default value if not provided
            }
            
            // Save to database
            User updatedUser = userService.updateUser(user.getId(), user);
            
            // Update session with new data
            session.setAttribute("loggedInUser", updatedUser);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Profile updated successfully!");
            return "redirect:/profile";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Failed to update profile: " + e.getMessage());
            return "redirect:/profile/edit";
        }
    }
}
