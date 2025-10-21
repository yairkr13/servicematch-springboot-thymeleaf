package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.service.LeaderboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/leaderboard")
public class LeaderboardController {
    
    private final LeaderboardService leaderboardService;
    
    public LeaderboardController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }
    
    @GetMapping
    public String viewLeaderboard(Model model) {
        var topProviders = leaderboardService.getTopProviders();
        model.addAttribute("providers", topProviders);
        
        // Check if there are providers without ratings
        boolean hasUnratedProviders = topProviders.stream()
            .anyMatch(provider -> !provider.hasRatings());
        model.addAttribute("hasUnratedProviders", hasUnratedProviders);
        
        // Check if we have enough rated providers for the podium
        long ratedProvidersCount = topProviders.stream()
            .filter(provider -> provider.hasRatings())
            .count();
        model.addAttribute("hasEnoughRatedProviders", ratedProvidersCount >= 3);
        
        return "leaderboard/leaderboardIndex";
    }
}