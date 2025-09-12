package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.dto.ServiceRequestDTO;
import com.yair_omer.ex4.servicematch.model.ServiceRequest;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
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

    public SeekerRequestsController(ServiceRequestService requestService, CategoryRepository categoryRepo) {
        this.requestService = requestService;
        this.categoryRepo = categoryRepo;
    }

    @GetMapping
    public String myRequests(@AuthenticationPrincipal UserDetails user, Model model) {
        List<ServiceRequest> requests = requestService.findMy(user.getUsername());
        model.addAttribute("requests", requests);
        return "requests/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("dto", new ServiceRequestDTO());
        model.addAttribute("categories", categoryRepo.findAll());
        return "requests/form";
    }

    @PostMapping
    public String create(@AuthenticationPrincipal UserDetails user,
                         @Valid @ModelAttribute("dto") ServiceRequestDTO dto,
                         BindingResult errors, Model model) {
        if (errors.hasErrors()) {
            model.addAttribute("categories", categoryRepo.findAll());
            return "requests/form";
        }
        ServiceRequest saved = requestService.create(user.getUsername(), dto);
        return "redirect:/requests/" + saved.getId();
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
        return "requests/view";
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
        return "requests/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @AuthenticationPrincipal UserDetails user,
                         @Valid @ModelAttribute("dto") ServiceRequestDTO dto,
                         BindingResult errors, Model model) {
        if (errors.hasErrors()) {
            model.addAttribute("categories", categoryRepo.findAll());
            model.addAttribute("id", id);
            return "requests/form";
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
}
