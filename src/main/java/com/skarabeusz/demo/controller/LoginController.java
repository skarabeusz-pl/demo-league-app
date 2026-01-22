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
public class LoginController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("login")
    public String showLoginForm(Model model) {
        model.addAttribute("activePage", "login");
        return "login";
    }
    
    @PostMapping("login")
    public String loginUser(@RequestParam String loginOrEmail,
                           @RequestParam String password,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        try {
            User user = userService.authenticateUser(loginOrEmail, password);
            
            // Store user in session
            session.setAttribute("loggedInUser", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getLogin());
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Welcome back, " + user.getLogin() + "!");
            return "redirect:/main";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/login";
        }
    }
    
    @GetMapping("logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("successMessage", "You have been logged out successfully.");
        return "redirect:/main";
    }
}
