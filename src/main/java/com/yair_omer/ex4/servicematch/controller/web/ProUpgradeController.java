package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.dto.PaymentFormDto;
import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pro")
public class ProUpgradeController {
    
    @Autowired
    private UserRepository userRepository;
    
    @GetMapping("/upgrade")
    public String showUpgradePage(Authentication auth, Model model) {
        // Get current user
        User currentUser = userRepository.findByEmailIgnoreCase(auth.getName()).orElse(null);
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        // Check if user is already PRO (with null safety)
        Boolean isPro = currentUser.getIsPro();
        if (Boolean.TRUE.equals(isPro)) {
            model.addAttribute("message", "You are already a PRO user!");
            return "pro/alreadyPro";
        }
        
        // Only allow seekers to upgrade
        if (!"SEEKER".equals(currentUser.getRole())) {
            model.addAttribute("message", "PRO upgrade is only available for seekers.");
            return "pro/notEligible";
        }
        
        model.addAttribute("user", currentUser);
        return "pro/upgrade";
    }
    
    @GetMapping("/payment")
    public String showPaymentPage(Authentication auth, Model model) {
        User currentUser = userRepository.findByEmailIgnoreCase(auth.getName()).orElse(null);
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        // Check if user is already PRO (with null safety)
        Boolean isPro = currentUser.getIsPro();
        if (Boolean.TRUE.equals(isPro)) {
            return "redirect:/pro/upgrade";
        }
        
        if (!"SEEKER".equals(currentUser.getRole())) {
            return "redirect:/pro/upgrade";
        }
        
        // Create payment form with only user's name pre-filled
        PaymentFormDto paymentForm = new PaymentFormDto();
        paymentForm.setCardholderName(currentUser.getFirstName() + " " + currentUser.getLastName());
        
        model.addAttribute("paymentForm", paymentForm);
        model.addAttribute("user", currentUser);
        return "pro/payment-simple";
    }
    
    @PostMapping("/payment")
    public String processPayment(@Valid @ModelAttribute("paymentForm") PaymentFormDto paymentForm,
                               BindingResult bindingResult,
                               Authentication auth,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        
        User currentUser = userRepository.findByEmailIgnoreCase(auth.getName()).orElse(null);
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        // Check if user is already PRO (with null safety)
        Boolean isPro = currentUser.getIsPro();
        if (Boolean.TRUE.equals(isPro)) {
            return "redirect:/pro/upgrade";
        }
        
        if (!"SEEKER".equals(currentUser.getRole())) {
            return "redirect:/pro/upgrade";
        }
        
        // Additional custom validation for expiry date
        if (paymentForm.getExpiryMonth() != null && paymentForm.getExpiryYear() != null &&
            !paymentForm.getExpiryMonth().trim().isEmpty() && !paymentForm.getExpiryYear().trim().isEmpty()) {
            
            try {
                int month = Integer.parseInt(paymentForm.getExpiryMonth());
                int year = Integer.parseInt(paymentForm.getExpiryYear());
                
                // Get current date
                java.time.LocalDate currentDate = java.time.LocalDate.now();
                int currentMonth = currentDate.getMonthValue();
                int currentYear = currentDate.getYear();
                
                // Check if expiry date is in the past
                if (year < currentYear || (year == currentYear && month < currentMonth)) {
                    bindingResult.rejectValue("expiryMonth", "error.expired", "Card expiry date cannot be in the past");
                }
                
            } catch (NumberFormatException e) {
                bindingResult.rejectValue("expiryMonth", "error.invalid", "Invalid expiry date format");
            }
        }
        
        // Check for validation errors
        if (bindingResult.hasErrors()) {
            model.addAttribute("user", currentUser);
            return "pro/payment-simple";
        }
        
        // Simulate payment processing (always successful for demo)
        try {
            // Simulate processing time
            Thread.sleep(500);
            
            // Upgrade user to PRO
            currentUser.setIsPro(true);
            userRepository.save(currentUser);
            
            System.out.println("✓ User " + currentUser.getEmail() + " upgraded to PRO");
            
            redirectAttributes.addFlashAttribute("success", "Congratulations! Your account has been upgraded to PRO.");
            return "redirect:/pro/success";
            
        } catch (Exception e) {
            System.err.println("Error processing payment for user " + currentUser.getEmail() + ": " + e.getMessage());
            bindingResult.reject("error.payment", "Payment processing failed. Please try again.");
            model.addAttribute("user", currentUser);
            return "pro/payment-simple";
        }
    }
    
    @GetMapping("/success")
    public String showSuccessPage(Authentication auth, Model model) {
        User currentUser = userRepository.findByEmailIgnoreCase(auth.getName()).orElse(null);
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("user", currentUser);
        return "pro/success";
    }
    

}