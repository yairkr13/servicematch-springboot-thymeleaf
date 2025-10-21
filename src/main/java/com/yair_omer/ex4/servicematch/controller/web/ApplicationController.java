package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.model.Application;
import com.yair_omer.ex4.servicematch.service.ApplicationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/applications")
public class ApplicationController {
    
    private final ApplicationService applicationService;
    
    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }
    
    /**
     * Provider applies to a request
     */
    @PostMapping("/apply/{requestId}")
    public String applyToRequest(@PathVariable Long requestId,
                               @RequestParam(value = "message", required = false) String message,
                               @AuthenticationPrincipal UserDetails user,
                               RedirectAttributes ra) {
        try {
            applicationService.applyToRequest(requestId, user.getUsername(), message);
            ra.addFlashAttribute("success", "Application submitted successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/browse";
    }
    
    /**
     * View applications for a request (for seeker)
     */
    @GetMapping("/request/{requestId}")
    public String viewApplicationsForRequest(@PathVariable Long requestId,
                                           @AuthenticationPrincipal UserDetails user,
                                           Model model) {
        try {
            List<Application> applications = applicationService.getApplicationsForRequest(requestId, user.getUsername());
            model.addAttribute("applications", applications);
            model.addAttribute("requestId", requestId);
            return "applications/applicationsList";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error/403";
        }
    }
    
    /**
     * Approve an application (seeker action)
     */
    @PostMapping("/approve/{applicationId}")
    public String approveApplication(@PathVariable Long applicationId,
                                   @AuthenticationPrincipal UserDetails user,
                                   RedirectAttributes ra) {
        try {
            applicationService.approveApplication(applicationId, user.getUsername());
            ra.addFlashAttribute("success", "Application approved successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/requests";
    }
    
    /**
     * Reject an application (seeker action)
     */
    @PostMapping("/reject/{applicationId}")
    public String rejectApplication(@PathVariable Long applicationId,
                                  @AuthenticationPrincipal UserDetails user,
                                  RedirectAttributes ra) {
        try {
            applicationService.rejectApplication(applicationId, user.getUsername());
            ra.addFlashAttribute("success", "Application rejected.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/requests";
    }
    
    /**
     * View provider's own applications
     */
    @GetMapping("/my")
    public String myApplications(@AuthenticationPrincipal UserDetails user, Model model) {
        List<Application> applications = applicationService.getProviderApplications(user.getUsername());
        model.addAttribute("applications", applications);
        return "applications/applicationsMy";
    }
}