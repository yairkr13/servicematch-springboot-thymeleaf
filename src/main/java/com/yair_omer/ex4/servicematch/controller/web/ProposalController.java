package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.model.*;
import com.yair_omer.ex4.servicematch.repo.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/proposals")
public class ProposalController {

    private final ProposalRepository proposals;
    private final ServiceRequestRepository requests;
    private final UserRepository users;

    public ProposalController(ProposalRepository proposals, ServiceRequestRepository requests, UserRepository users) {
        this.proposals = proposals;
        this.requests = requests;
        this.users = users;
    }

    /** רשימת ההצעות שה־provider שלי שלח */
    @GetMapping
    public String mine(Authentication auth, Model model) {
        User me = users.findByEmailIgnoreCase(auth.getName()).orElseThrow();
        model.addAttribute("items", proposals.findAllByProviderOrderByCreatedAtDesc(me));
        return "proposals/proposalsList";
    }

    /** טופס יצירת הצעה חדשה עבור בקשה */
    @GetMapping("/new")
    public String newForm(@RequestParam Long requestId, Model model) {
        ServiceRequest req = requests.findById(requestId).orElseThrow();
        model.addAttribute("req", req);
        model.addAttribute("proposal", new Proposal());
        return "proposals/proposalsForm";
    }

    /** שליחת הצעה */
    @PostMapping
    public String create(@RequestParam Long requestId,
                         @RequestParam BigDecimal price,
                         @RequestParam String message,
                         Authentication auth) {
        ServiceRequest req = requests.findById(requestId).orElseThrow();
        User provider = users.findByEmailIgnoreCase(auth.getName()).orElseThrow();

        Proposal p = new Proposal();
        p.setServiceRequest(req);
        p.setProvider(provider);
        p.setPrice(price);
        p.setMessage(message);
        p.setStatus(ProposalStatus.PENDING);

        proposals.save(p);
        return "redirect:/proposals";
    }
}
