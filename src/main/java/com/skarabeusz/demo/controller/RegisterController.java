package com.skarabeusz.demo.controller;

import com.skarabeusz.demo.model.User;
import com.skarabeusz.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegisterController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("activePage", "register");
        return "register";
    }
    
    @PostMapping("register")
    public String registerUser(@ModelAttribute User user, 
                              RedirectAttributes redirectAttributes) {
        try {
            userService.registerUser(user);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Registration successful! Welcome, " + user.getLogin() + "!");
            return "redirect:/main";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/register";
        }
    }
}
