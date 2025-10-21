package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.model.Application;
import com.yair_omer.ex4.servicematch.service.ProviderRatingService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/ratings")
public class RatingController {
    
    private final ProviderRatingService ratingService;
    
    public RatingController(ProviderRatingService ratingService) {
        this.ratingService = ratingService;
    }
    
    /**
     * Show rateable applications for seeker
     */
    @GetMapping("/pending")
    public String pendingRatings(@AuthenticationPrincipal UserDetails user, Model model) {
        try {
            List<Application> rateableApps = ratingService.getRateableApplications(user.getUsername());
            
            model.addAttribute("applications", rateableApps);
            return "ratings/ratingsPending";
        } catch (Exception e) {
            // Log the error for debugging
            System.err.println("Error in pendingRatings for user " + user.getUsername() + ": " + e.getMessage());
            e.printStackTrace();
            
            // Add error message and return with empty list
            model.addAttribute("applications", List.of());
            model.addAttribute("error", "Unable to load pending ratings: " + e.getMessage());
            return "ratings/ratingsPending";
        }
    }
    
    /**
     * Show rating form for specific application
     */
    @GetMapping("/rate/{applicationId}")
    public String rateForm(@PathVariable Long applicationId,
                          @AuthenticationPrincipal UserDetails user,
                          Model model) {
        if (!ratingService.canRateApplication(applicationId, user.getUsername())) {
            model.addAttribute("error", "You cannot rate this application");
            return "error/403";
        }
        
        model.addAttribute("applicationId", applicationId);
        return "ratings/ratingsForm";
    }
    
    /**
     * Submit rating
     */
    @PostMapping("/rate/{applicationId}")
    public String submitRating(@PathVariable Long applicationId,
                              @RequestParam Integer rating,
                              @RequestParam(required = false) String comment,
                              @AuthenticationPrincipal UserDetails user,
                              RedirectAttributes ra) {
        try {
            ratingService.rateProvider(applicationId, user.getUsername(), rating, comment);
            ra.addFlashAttribute("success", "Rating submitted successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/requests";
    }
}