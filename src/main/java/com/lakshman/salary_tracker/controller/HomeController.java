package com.lakshman.salary_tracker.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    
    @GetMapping("/")
    public String home() {
        return "redirect:/oauth2/authorization/google";
    }
    
    @GetMapping("/login")
    public String login() {
        return "redirect:/oauth2/authorization/google";
    }
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                String userName = authentication.getName();
                model.addAttribute("userName", userName);
            } else {
                model.addAttribute("userName", "User");
            }
        } catch (Exception e) {
            model.addAttribute("userName", "User");
        }
        return "dashboard";
    }
}
