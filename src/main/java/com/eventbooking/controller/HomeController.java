package com.eventbooking.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Home Controller
 * 
 * Handles the root path and serves the frontend application.
 */
@Controller
public class HomeController {

    /**
     * Serve the main application page
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/index.html";
    }

    /**
     * Handle login page redirect
     */
    @GetMapping("/login")
    public String login() {
        return "redirect:/index.html";
    }
}
