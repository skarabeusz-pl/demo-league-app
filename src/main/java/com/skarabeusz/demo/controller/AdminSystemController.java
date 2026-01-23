package com.skarabeusz.demo.controller;

import com.skarabeusz.demo.model.CompetitionSystem;
import com.skarabeusz.demo.model.User;
import com.skarabeusz.demo.service.SystemService;
import com.skarabeusz.demo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/systems")
public class AdminSystemController {
    
    private static final String ATTR_SYSTEMS = "systems";
    private static final String ATTR_ACTIVE_PAGE = "activePage";
    private static final String ATTR_SUCCESS = "success";
    private static final String ATTR_ERROR = "error";
    private static final String REDIRECT_ADMIN_SYSTEMS = "redirect:/admin/systems";
    
    private final SystemService systemService;
    private final UserService userService;
    
    public AdminSystemController(SystemService systemService, UserService userService) {
        this.systemService = systemService;
        this.userService = userService;
    }
    
    @GetMapping
    public String listSystems(Model model) {
        List<CompetitionSystem> systems = systemService.getAllSystems();
        model.addAttribute(ATTR_SYSTEMS, systems);
        model.addAttribute(ATTR_ACTIVE_PAGE, ATTR_SYSTEMS);
        return "admin/systems";
    }
    
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        model.addAttribute(ATTR_ACTIVE_PAGE, ATTR_SYSTEMS);
        return "admin/system-create";
    }
    
    @PostMapping("/create")
    public String createSystem(@RequestParam String name,
                               @RequestParam String abbreviation,
                               @RequestParam Long ownerId,
                               @RequestParam(required = false) String logoUrl,
                               RedirectAttributes redirectAttributes) {
        try {
            User owner = userService.getUserById(ownerId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            systemService.createSystem(name, abbreviation, owner, logoUrl);
            redirectAttributes.addFlashAttribute(ATTR_SUCCESS, "System created successfully!");
            return REDIRECT_ADMIN_SYSTEMS;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, "Error creating system: " + e.getMessage());
            return "redirect:/admin/systems/create";
        }
    }
    
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            CompetitionSystem system = systemService.getSystemById(id)
                    .orElseThrow(() -> new IllegalArgumentException("System not found"));
            
            List<User> users = userService.getAllUsers();
            model.addAttribute("system", system);
            model.addAttribute("users", users);
            model.addAttribute(ATTR_ACTIVE_PAGE, ATTR_SYSTEMS);
            return "admin/system-edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, e.getMessage());
            return REDIRECT_ADMIN_SYSTEMS;
        }
    }
    
    @PostMapping("/{id}/edit")
    public String updateSystem(@PathVariable Long id,
                               @RequestParam String name,
                               @RequestParam String abbreviation,
                               @RequestParam Long ownerId,
                               @RequestParam(required = false) String logoUrl,
                               RedirectAttributes redirectAttributes) {
        try {
            User owner = userService.getUserById(ownerId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            systemService.updateSystem(id, name, abbreviation, owner, logoUrl);
            redirectAttributes.addFlashAttribute(ATTR_SUCCESS, "System updated successfully!");
            return REDIRECT_ADMIN_SYSTEMS;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, "Error updating system: " + e.getMessage());
            return "redirect:/admin/systems/" + id + "/edit";
        }
    }
    
    @GetMapping("/{id}")
    public String viewSystem(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            CompetitionSystem system = systemService.getSystemById(id)
                    .orElseThrow(() -> new IllegalArgumentException("System not found"));
            
            model.addAttribute("system", system);
            model.addAttribute(ATTR_ACTIVE_PAGE, ATTR_SYSTEMS);
            return "admin/system-detail";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, e.getMessage());
            return REDIRECT_ADMIN_SYSTEMS;
        }
    }
    
    @PostMapping("/{id}/delete")
    public String deleteSystem(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            systemService.deleteSystem(id);
            redirectAttributes.addFlashAttribute(ATTR_SUCCESS, "System deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, "Error deleting system: " + e.getMessage());
        }
        return REDIRECT_ADMIN_SYSTEMS;
    }
}
