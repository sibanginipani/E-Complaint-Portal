package com.electricity.complaint_portal.controller;
import com.electricity.complaint_portal.entity.Complaint;
import com.electricity.complaint_portal.entity.Consumer;
import com.electricity.complaint_portal.service.ComplaintService;
import com.electricity.complaint_portal.service.ConsumerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private ConsumerService consumerService;
    @Autowired
    private ComplaintService complaintService;
    @GetMapping("/login")
    public String showAdminLoginForm(HttpSession session) {
        if (session.getAttribute("loggedInAdmin") != null) {
            return "redirect:/admin/dashboard";
        }
        return "admin-login";
    }
    @PostMapping("/login")
    public String loginAdmin(@RequestParam("username") String username,
                             @RequestParam("password") String password,
                             HttpSession session,
                             Model model) {
        if ("admin".equals(username) && "admin123".equals(password)) {
            session.setAttribute("loggedInAdmin", username);
            return "redirect:/admin/dashboard";
        } else {
            model.addAttribute("errorMsg", "Invalid Admin Username or Password!");
            model.addAttribute("username", username);
            return "admin-login";
        }
    }
    @GetMapping("/dashboard")
    public String showAdminDashboard(HttpSession session, Model model) {
        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/admin/login";
        }
        long totalConsumers = consumerService.getAllConsumers().size();
        long totalComplaints = complaintService.getAllComplaints().size();
        long pendingComplaints = complaintService.getCountByStatus("Pending");
        long resolvedComplaints = complaintService.getCountByStatus("Resolved");
        model.addAttribute("totalConsumers", totalConsumers);
        model.addAttribute("totalComplaints", totalComplaints);
        model.addAttribute("pendingComplaints", pendingComplaints);
        model.addAttribute("resolvedComplaints", resolvedComplaints);
        return "admin-dashboard";
    }
    @GetMapping("/consumers")
    public String listConsumers(@RequestParam(value = "search", required = false) String search,
                                HttpSession session,
                                Model model) {
        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/admin/login";
        }
        List<Consumer> consumers = consumerService.searchConsumers(search);
        model.addAttribute("consumers", consumers);
        model.addAttribute("searchQuery", search);
        return "consumer-list";
    }
        @GetMapping("/complaints")
    public String listComplaints(@RequestParam(value = "search", required = false) String search,
                                 @RequestParam(value = "status", required = false, defaultValue = "ALL") String status,
                                 HttpSession session,
                                 Model model) {
        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/admin/login";
        }
        List<Complaint> complaints = complaintService.searchAndFilterComplaints(search, status);
        
        // Group complaints by Consumer in insert order
        Map<Consumer, List<Complaint>> groupedComplaints = complaints.stream()
                .collect(Collectors.groupingBy(
                        Complaint::getConsumer,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
                
        model.addAttribute("groupedComplaints", groupedComplaints);
        model.addAttribute("searchQuery", search);
        model.addAttribute("selectedStatus", status);
        return "complaint-list";
    }
    @GetMapping("/complaints/update/{id}")
    public String showUpdateStatusForm(@PathVariable("id") Long complaintId,
                                       HttpSession session,
                                       Model model) {
        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/admin/login";
        }
        Complaint complaint = complaintService.getAllComplaints().stream()
                .filter(c -> c.getComplaintId().equals(complaintId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Complaint not found!"));
        model.addAttribute("complaint", complaint);
        return "update-complaint";
    }
    @PostMapping("/complaints/update/{id}")
    public String updateComplaintStatus(@PathVariable("id") Long complaintId,
                                        @RequestParam("status") String status,
                                        HttpSession session,
                                        Model model) {
        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/admin/login";
        }
        try {
            complaintService.updateComplaintStatus(complaintId, status);
            return "redirect:/admin/complaints";
        } catch (RuntimeException e) {
            model.addAttribute("errorMsg", e.getMessage());
            return "update-complaint";
        }
    }
    @GetMapping("/logout")
    public String adminLogout(HttpSession session) {
        session.removeAttribute("loggedInAdmin");
        return "redirect:/admin/login";
    }
}
