package com.skarabeusz.demo.controller;

import com.skarabeusz.demo.model.User;
import com.skarabeusz.demo.model.UserRole;
import com.skarabeusz.demo.service.UserService;
import com.skarabeusz.demo.service.TeamService;
import com.skarabeusz.demo.service.CompetitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private TeamService teamService;
    
    @Autowired
    private CompetitionService competitionService;
    
    // Check if user is admin
    private boolean isAdmin(HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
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
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied. Admin privileges required.");
            return "redirect:/main";
        }
        
        // Get statistics
        model.addAttribute("totalUsers", userService.getAllUsers().size());
        model.addAttribute("totalTeams", teamService.getAllTeams().size());
        model.addAttribute("totalCompetitions", competitionService.getAllCompetitions().size());
        model.addAttribute("activePage", "admin");
        
        return "admin/dashboard";
    }
    
    // ========== USER MANAGEMENT ==========
    
    @GetMapping("/users")
    public String manageUsers(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied. Admin privileges required.");
            return "redirect:/main";
        }
        
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("activePage", "admin");
        return "admin/users";
    }
    
    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/main";
        }
        
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "User deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete user: " + e.getMessage());
        }
        
        return "redirect:/admin/users";
    }
    
    @PostMapping("/users/{id}/role")
    public String updateUserRole(@PathVariable Long id, @RequestParam String role, 
                                 HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/main";
        }
        
        try {
            User user = userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
            user.setRole(UserRole.valueOf(role));
            userService.updateUser(id, user);
            redirectAttributes.addFlashAttribute("successMessage", "User role updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update role: " + e.getMessage());
        }
        
        return "redirect:/admin/users";
    }
}
