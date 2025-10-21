package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.dto.ServiceRequestDTO;
import com.yair_omer.ex4.servicematch.exception.RequestLimitExceededException;
import com.yair_omer.ex4.servicematch.model.ServiceRequest;
import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.repo.ApplicationRepository;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import com.yair_omer.ex4.servicematch.service.ServiceRequestService;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/requests")
public class SeekerRequestsController {
    private final ServiceRequestService requestService;
    private final CategoryRepository categoryRepo;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;

    public SeekerRequestsController(ServiceRequestService requestService, CategoryRepository categoryRepo, 
                                  UserRepository userRepository, ApplicationRepository applicationRepository) {
        this.requestService = requestService;
        this.categoryRepo = categoryRepo;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
    }

    @GetMapping
    public String myRequests(@AuthenticationPrincipal UserDetails user, Model model) {
        List<ServiceRequest> requests = requestService.findMy(user.getUsername());
        
        // Create a map to store application counts for each request
        java.util.Map<Long, Long> applicationCounts = new java.util.HashMap<>();
        for (ServiceRequest request : requests) {
            long count = applicationRepository.findByServiceRequestId(request.getId()).size();
            applicationCounts.put(request.getId(), count);
        }
        
        // Add request limit information for UI
        User currentUser = userRepository.findByEmailIgnoreCase(user.getUsername()).orElse(null);
        boolean isPro = currentUser != null && Boolean.TRUE.equals(currentUser.getIsPro());
        long activeRequestCount = requestService.countActiveRequests(user.getUsername());
        boolean canCreateNewRequest = requestService.canCreateNewRequest(user.getUsername());
        
        model.addAttribute("requests", requests);
        model.addAttribute("applicationCounts", applicationCounts);
        model.addAttribute("isPro", isPro);
        model.addAttribute("activeRequestCount", activeRequestCount);
        model.addAttribute("canCreateNewRequest", canCreateNewRequest);
        
        return "requests/requestsList";
    }

    @GetMapping("/new")
    public String newForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        // Check if user can create new request
        if (!requestService.canCreateNewRequest(userDetails.getUsername())) {
            // User has reached the limit, pass flag to show modal
            model.addAttribute("atRequestLimit", true);
        }
        
        model.addAttribute("dto", new ServiceRequestDTO());
        model.addAttribute("categories", categoryRepo.findAll());
        
        // Pass user premium status for AI generation feature
        User user = userRepository.findByEmailIgnoreCase(userDetails.getUsername()).orElse(null);
        boolean isPremium = user != null && user.getIsPro() != null && user.getIsPro();
        System.out.println("DEBUG: User " + userDetails.getUsername() + " isPro: " + (user != null ? user.getIsPro() : "user not found") + ", final isPremium: " + isPremium);
        model.addAttribute("userIsPremium", isPremium);
        
        // Add request limit info
        long activeRequestCount = requestService.countActiveRequests(userDetails.getUsername());
        model.addAttribute("activeRequestCount", activeRequestCount);
        
        return "requests/requestsForm";
    }

    @PostMapping
    public String create(@AuthenticationPrincipal UserDetails user,
                         @Valid @ModelAttribute("dto") ServiceRequestDTO dto,
                         BindingResult errors, Model model) {
        if (errors.hasErrors()) {
            model.addAttribute("categories", categoryRepo.findAll());
            // Re-add user info for form
            User userEntity = userRepository.findByEmailIgnoreCase(user.getUsername()).orElse(null);
            boolean isPremium = userEntity != null && userEntity.getIsPro() != null && userEntity.getIsPro();
            model.addAttribute("userIsPremium", isPremium);
            long activeRequestCount = requestService.countActiveRequests(user.getUsername());
            model.addAttribute("activeRequestCount", activeRequestCount);
            return "requests/requestsForm";
        }
        
        try {
            ServiceRequest saved = requestService.create(user.getUsername(), dto);
            return "redirect:/requests/" + saved.getId();
        } catch (RequestLimitExceededException e) {
            // Handle request limit exceeded
            model.addAttribute("categories", categoryRepo.findAll());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("atRequestLimit", true);
            
            // Re-add user info for form
            User userEntity = userRepository.findByEmailIgnoreCase(user.getUsername()).orElse(null);
            boolean isPremium = userEntity != null && userEntity.getIsPro() != null && userEntity.getIsPro();
            model.addAttribute("userIsPremium", isPremium);
            long activeRequestCount = requestService.countActiveRequests(user.getUsername());
            model.addAttribute("activeRequestCount", activeRequestCount);
            
            return "requests/requestsForm";
        }
    }

    @PostMapping("/{id}/progress")
    public String markInProgress(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        requestService.inProgress(id, user.getUsername());
        return "redirect:/requests/" + id;
    }

    @PostMapping("/{id}/reopen")
    public String reopen(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        requestService.reopen(id, user.getUsername());
        return "redirect:/requests/" + id;
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, @AuthenticationPrincipal UserDetails user, Model model) {
        ServiceRequest req = requestService.findByIdForOwner(id, user.getUsername());
        model.addAttribute("req", req);
        return "requests/requestsView";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, @AuthenticationPrincipal UserDetails user, Model model) {
        ServiceRequest req = requestService.findByIdForOwner(id, user.getUsername());
        ServiceRequestDTO dto = new ServiceRequestDTO();
        dto.setTitle(req.getTitle());
        dto.setDescription(req.getDescription());
        dto.setCategoryId(req.getCategory().getId());
        dto.setDesiredDate(req.getDesiredDate());
        model.addAttribute("dto", dto);
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("id", id);
        
        // Pass user premium status for AI generation feature
        User userEntity = userRepository.findByEmailIgnoreCase(user.getUsername()).orElse(null);
        boolean isPremium = userEntity != null && userEntity.getIsPro() != null && userEntity.getIsPro();
        System.out.println("DEBUG: Edit form - User " + user.getUsername() + " isPro: " + (userEntity != null ? userEntity.getIsPro() : "user not found") + ", final isPremium: " + isPremium);
        model.addAttribute("userIsPremium", isPremium);
        
        // Add request limit info (for consistency, though editing doesn't create new requests)
        long activeRequestCount = requestService.countActiveRequests(user.getUsername());
        model.addAttribute("activeRequestCount", activeRequestCount);
        
        return "requests/requestsForm";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @AuthenticationPrincipal UserDetails user,
                         @Valid @ModelAttribute("dto") ServiceRequestDTO dto,
                         BindingResult errors, Model model) {
        if (errors.hasErrors()) {
            model.addAttribute("categories", categoryRepo.findAll());
            model.addAttribute("id", id);
            // Re-add user info for form
            User userEntity = userRepository.findByEmailIgnoreCase(user.getUsername()).orElse(null);
            boolean isPremium = userEntity != null && userEntity.getIsPro() != null && userEntity.getIsPro();
            model.addAttribute("userIsPremium", isPremium);
            long activeRequestCount = requestService.countActiveRequests(user.getUsername());
            model.addAttribute("activeRequestCount", activeRequestCount);
            return "requests/requestsForm";
        }
        requestService.update(id, user.getUsername(), dto);
        return "redirect:/requests/" + id;
    }

    @PostMapping("/{id}/close")
    public String close(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        requestService.close(id, user.getUsername());
        return "redirect:/requests/" + id;
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        requestService.cancel(id, user.getUsername());
        return "redirect:/requests/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        requestService.delete(id, user.getUsername());
        return "redirect:/requests?deleted=true";
    }
}
