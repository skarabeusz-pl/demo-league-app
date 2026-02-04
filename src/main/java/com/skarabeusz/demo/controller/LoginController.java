package com.skarabeusz.demo.controller;

import com.skarabeusz.demo.model.User;
import com.skarabeusz.demo.service.UserService;
import com.skarabeusz.demo.util.Constants;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {
    
    private final UserService userService;
    
    public LoginController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("login")
    public String showLoginForm(Model model) {
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.VIEW_LOGIN);
        return Constants.VIEW_LOGIN;
    }
    
    @PostMapping("login")
    public String loginUser(@RequestParam String loginOrEmail,
                           @RequestParam String password,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        try {
            User user = userService.authenticateUser(loginOrEmail, password);
            
            // Store user in session
            session.setAttribute(Constants.SESSION_USER, user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getLogin());
            
            redirectAttributes.addFlashAttribute(Constants.FLASH_SUCCESS_MESSAGE, 
                "Welcome back, " + user.getLogin() + "!");
            return Constants.REDIRECT_MAIN;
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, e.getMessage());
            return Constants.REDIRECT_LOGIN;
        }
    }
    
    @GetMapping("logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute(Constants.FLASH_SUCCESS_MESSAGE, "You have been logged out successfully.");
        return Constants.REDIRECT_MAIN;
    }
}
