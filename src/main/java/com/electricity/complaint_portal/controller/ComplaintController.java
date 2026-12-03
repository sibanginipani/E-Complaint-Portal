package com.electricity.complaint_portal.controller;
import com.electricity.complaint_portal.dto.ComplaintDto;
import com.electricity.complaint_portal.entity.Complaint;
import com.electricity.complaint_portal.entity.Consumer;
import com.electricity.complaint_portal.service.ComplaintService;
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
import java.util.Arrays;
import java.util.List;
@Controller
public class ComplaintController {
    @Autowired
    private ComplaintService complaintService;
    @Autowired
    private ConsumerService consumerService;
    private final List<String> complaintTypes = Arrays.asList(
            "Power Failure",
            "Meter Not Working",
            "Voltage Fluctuation",
            "Wrong Bill Generated",
            "New Meter Installation",
            "Meter Replacement",
            "Pole Damage",
            "Street Light Not Working",
            "Transformer Issue",
            "Other"
    );
    @GetMapping("/complaint/raise")
    public String showRaiseComplaintForm(Model model, HttpSession session) {
        Consumer loggedIn = (Consumer) session.getAttribute("loggedInConsumer");
        if (loggedIn == null) {
            return "redirect:/login";
        }       
        model.addAttribute("complaint", new ComplaintDto());
        model.addAttribute("complaintTypes", complaintTypes);
        model.addAttribute("currentDate", java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd-MMM-yyyy")));
        return "raise-complaint";
    }
    @PostMapping("/complaint/raise")
    public String raiseComplaint(@Valid @ModelAttribute("complaint") ComplaintDto dto,
                                 BindingResult result,
                                 HttpSession session,
                                 Model model) {
        Consumer loggedIn = (Consumer) session.getAttribute("loggedInConsumer");
        if (loggedIn == null) {
            return "redirect:/login";
        }
        if (result.hasErrors()) {
            model.addAttribute("complaintTypes", complaintTypes);
            model.addAttribute("currentDate", java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd-MMM-yyyy")));
            return "raise-complaint";
        }
        try {
            complaintService.raiseComplaint(dto, loggedIn.getConsumerId());
            return "redirect:/complaint/my-complaints";
        } catch (RuntimeException e) {
            model.addAttribute("errorMsg", e.getMessage());
            model.addAttribute("complaintTypes", complaintTypes);
            model.addAttribute("currentDate", java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd-MMM-yyyy")));
            return "raise-complaint";
        }
    }
    @GetMapping("/complaint/my-complaints")
    public String showMyComplaints(HttpSession session, Model model) {
        Consumer loggedIn = (Consumer) session.getAttribute("loggedInConsumer");
        if (loggedIn == null) {
            return "redirect:/login";
        }
        Consumer consumer = consumerService.getConsumerById(loggedIn.getConsumerId());
        List<Complaint> complaints = complaintService.getComplaintHistory(consumer);
        model.addAttribute("complaints", complaints);
        return "my-complaints";
    }
}
