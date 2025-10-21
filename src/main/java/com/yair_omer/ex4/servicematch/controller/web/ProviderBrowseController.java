package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.model.RequestStatus;
import com.yair_omer.ex4.servicematch.model.ServiceRequest;
import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import com.yair_omer.ex4.servicematch.repo.ServiceRequestRepository;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import com.yair_omer.ex4.servicematch.service.ApplicationService;
import com.yair_omer.ex4.servicematch.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@PreAuthorize("hasRole('PROVIDER')")
public class ProviderBrowseController {

    private final ServiceRequestRepository requestRepo;
    private final CategoryRepository categoryRepo;
    private final ApplicationService applicationService;
    private final UserRepository userRepository;
    
    @Autowired
    private SessionService sessionService;

    public ProviderBrowseController(ServiceRequestRepository requestRepo, 
                                  CategoryRepository categoryRepo,
                                  ApplicationService applicationService,
                                  UserRepository userRepository) {
        this.requestRepo = requestRepo;
        this.categoryRepo = categoryRepo;
        this.applicationService = applicationService;
        this.userRepository = userRepository;
    }

    @GetMapping("/browse")
    public String browse(@RequestParam(value = "cat", required = false) Long categoryId,
                         @AuthenticationPrincipal UserDetails user,
                         Model model) {
        
        System.out.println("DEBUG: Browse controller called with categoryId: " + categoryId + ", user: " + user.getUsername());
        
        try {
            // Store category preference in session
            if (categoryId != null) {
                sessionService.setUserPreference("browseCategory", categoryId.toString());
            }
            
            List<ServiceRequest> requests;
            try {
                System.out.println("DEBUG: Fetching requests from repository...");
                requests = (categoryId == null)
                        ? requestRepo.findAllByStatusOrderByCreatedAtDesc(RequestStatus.OPEN)
                        : requestRepo.findAllByStatusAndCategory_IdOrderByCreatedAtDesc(RequestStatus.OPEN, categoryId);
                System.out.println("DEBUG: Found " + (requests != null ? requests.size() : 0) + " requests");
            } catch (Exception e) {
                System.err.println("Error fetching requests: " + e.getMessage());
                e.printStackTrace();
                requests = new java.util.ArrayList<>(); // Empty list if error
            }

            System.out.println("DEBUG: Adding model attributes...");
            model.addAttribute("requests", requests != null ? requests : new java.util.ArrayList<>());
            
            System.out.println("DEBUG: Adding categories...");
            model.addAttribute("categories", categoryRepo.findAll());
            model.addAttribute("selectedCat", categoryId);
            
            System.out.println("DEBUG: Adding application service...");
            model.addAttribute("applicationService", applicationService);
            
            // Get the actual User object for the template
            User currentUser = userRepository.findByEmailIgnoreCase(user.getUsername()).orElse(null);
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("currentUserEmail", user.getUsername());
            
            System.out.println("DEBUG: Adding session data...");
            model.addAttribute("recentRequests", sessionService.getRecentRequests());
            
            System.out.println("DEBUG: Testing request access...");
            if (requests != null && !requests.isEmpty()) {
                ServiceRequest firstRequest = requests.get(0);
                System.out.println("DEBUG: First request title: " + firstRequest.getTitle());
                System.out.println("DEBUG: First request seeker: " + (firstRequest.getSeeker() != null ? firstRequest.getSeeker().getFirstName() : "NULL"));
                System.out.println("DEBUG: First request category: " + (firstRequest.getCategory() != null ? firstRequest.getCategory().getName() : "NULL"));
                
                // Test the application service call that might be causing issues
                try {
                    boolean hasApplied = applicationService.hasProviderApplied(firstRequest.getId(), user.getUsername());
                    System.out.println("DEBUG: hasProviderApplied test successful: " + hasApplied);
                } catch (Exception e) {
                    System.err.println("DEBUG: hasProviderApplied test failed: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            
            System.out.println("DEBUG: Returning browse/browseList template");
            return "browse/browseList";
            
        } catch (Exception e) {
            System.err.println("Error in browse controller: " + e.getMessage());
            e.printStackTrace();
            
            // Return with empty data to show "no requests" message
            model.addAttribute("requests", new java.util.ArrayList<>());
            model.addAttribute("categories", new java.util.ArrayList<>());
            model.addAttribute("selectedCat", categoryId);
            model.addAttribute("error", "Unable to load requests at this time. Please try again later: " + e.getMessage());
            
            return "browse/browseList";
        }
    }
    
    @GetMapping("/browse/debug")
    public String debugBrowse(Model model) {
        try {
            System.out.println("=== DEBUG BROWSE ===");
            
            // Check basic counts
            long requestCount = requestRepo.count();
            long categoryCount = categoryRepo.count();
            System.out.println("Total requests: " + requestCount);
            System.out.println("Total categories: " + categoryCount);
            
            // Check open requests
            List<ServiceRequest> openRequests = requestRepo.findAllByStatusOrderByCreatedAtDesc(RequestStatus.OPEN);
            System.out.println("Open requests: " + openRequests.size());
            
            for (ServiceRequest req : openRequests) {
                System.out.println("- " + req.getTitle() + " (Category: " + 
                    (req.getCategory() != null ? req.getCategory().getName() : "NULL") + 
                    ", Seeker: " + (req.getSeeker() != null ? req.getSeeker().getFirstName() : "NULL") + ")");
            }
            
            model.addAttribute("requestCount", requestCount);
            model.addAttribute("categoryCount", categoryCount);
            model.addAttribute("openRequests", openRequests);
            
            return "debug/browse-debug";
            
        } catch (Exception e) {
            System.err.println("Debug error: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", e.getMessage());
            return "error/500";
        }
    }
    
    @GetMapping("/browse/request/{id}")
    public String viewRequestFromBrowse(@PathVariable Long id, Model model) {
        try {
            // Use the method that explicitly fetches category and seeker
            ServiceRequest request = requestRepo.findWithCategoryById(id)
                    .orElseThrow(() -> new RuntimeException("Request not found with id: " + id));
            
            // Add to recent requests in session
            sessionService.addRecentRequest(id, request.getTitle());
            
            model.addAttribute("request", request);
            model.addAttribute("recentRequests", sessionService.getRecentRequests());
            return "browse/browseRequestDetails";
        } catch (Exception e) {
            System.err.println("Error in viewRequestFromBrowse: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Unable to load request details: " + e.getMessage());
            return "browse/browseList";
        }
    }
}
