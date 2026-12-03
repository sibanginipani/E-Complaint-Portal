package com.electricity.complaint_portal.controller;

import com.electricity.complaint_portal.dto.ConsumerRegisterDto;
import com.electricity.complaint_portal.entity.Consumer;
import com.electricity.complaint_portal.service.ConsumerService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ConsumerController {

    @Autowired
    private ConsumerService consumerService;

    @GetMapping("/")                        // Show gateway selection page
    public String home() {
        return "index";
    }

    @GetMapping("/register")               // GET Registration Form
    public String showRegistrationForm(Model model, HttpSession session) {
        if (session.getAttribute("loggedInConsumer") != null) {            // If already logged in, redirect to dashboard
            return "redirect:/consumer/dashboard";
        }
        model.addAttribute("consumer", new ConsumerRegisterDto());
        return "register";
    }

    @PostMapping("/register")                                       // POST Registration Submit
    public String registerConsumer(@Valid @ModelAttribute("consumer") ConsumerRegisterDto dto,
                                   BindingResult result,
                                   Model model) {
        if (result.hasErrors()) {
            return "register";
        }
        try {
            Consumer registered = consumerService.registerConsumer(dto);
            model.addAttribute("successMsg", "Registration successful! Your Consumer Number is: " 
                               + registered.getConsumerNumber() + ". Please login below.");
            return "login";
        } catch (RuntimeException e) {
            model.addAttribute("errorMsg", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/login")                              // GET Login Form
    public String showLoginForm(HttpSession session) {
        if (session.getAttribute("loggedInConsumer") != null) {
            return "redirect:/consumer/dashboard";
        }
        return "login";
    }

    @PostMapping("/login")                                    // POST Login Submit
    public String loginConsumer(@RequestParam("consumerNumber") String consumerNumber,
                                @RequestParam("password") String password,
                                HttpSession session,
                                Model model) {
        try {
            Consumer consumer = consumerService.loginConsumer(consumerNumber, password);
            session.setAttribute("loggedInConsumer", consumer);
            return "redirect:/consumer/dashboard";
        } catch (RuntimeException e) {
            model.addAttribute("errorMsg", e.getMessage());
            model.addAttribute("consumerNumber", consumerNumber);
            return "login";
        }
    }

    @GetMapping("/consumer/dashboard")                             // GET Consumer Dashboard
    public String showDashboard(HttpSession session, Model model) {
        Consumer loggedIn = (Consumer) session.getAttribute("loggedInConsumer");
        if (loggedIn == null) {
            return "redirect:/login";
        }
        Consumer currentConsumer = consumerService.getConsumerById(loggedIn.getConsumerId());        // Refresh consumer data from DB
        model.addAttribute("consumer", currentConsumer);
        return "consumer-dashboard";
    }

    @GetMapping("/profile")                                      // GET Consumer Profile
    public String showProfile(HttpSession session, Model model) {
        Consumer loggedIn = (Consumer) session.getAttribute("loggedInConsumer");
        if (loggedIn == null) {
            return "redirect:/login";
        }
        Consumer currentConsumer = consumerService.getConsumerById(loggedIn.getConsumerId());
        model.addAttribute("consumer", currentConsumer);
        return "profile";
    }

    @GetMapping("/logout")                     // GET Logout
    public String logout(HttpSession session) {
        session.invalidate();                  // Clear session
        return "redirect:/login";
    }
}
