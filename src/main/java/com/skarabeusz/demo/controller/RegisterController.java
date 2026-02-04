package com.skarabeusz.demo.controller;

import com.skarabeusz.demo.model.User;
import com.skarabeusz.demo.service.UserService;
import com.skarabeusz.demo.util.Constants;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegisterController {
    
    private final UserService userService;
    
    public RegisterController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.VIEW_REGISTER);
        return Constants.VIEW_REGISTER;
    }
    
    @PostMapping("register")
    public String registerUser(@ModelAttribute User user, 
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        try {
            User registeredUser = userService.registerUser(user);
            
            // Auto-login after registration
            session.setAttribute(Constants.SESSION_USER, registeredUser);
            session.setAttribute("userId", registeredUser.getId());
            session.setAttribute("username", registeredUser.getLogin());
            
            redirectAttributes.addFlashAttribute(Constants.FLASH_SUCCESS_MESSAGE, 
                "Registration successful! Welcome, " + user.getLogin() + "!");
            return Constants.REDIRECT_MAIN;
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(Constants.FLASH_ERROR_MESSAGE, e.getMessage());
            return Constants.REDIRECT_REGISTER;
        }
    }
}
