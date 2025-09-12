package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.model.RequestStatus;
import com.yair_omer.ex4.servicematch.model.ServiceRequest;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import com.yair_omer.ex4.servicematch.repo.ServiceRequestRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@PreAuthorize("hasRole('PROVIDER')")
public class ProviderBrowseController {

    private final ServiceRequestRepository requestRepo;
    private final CategoryRepository categoryRepo;

    public ProviderBrowseController(ServiceRequestRepository requestRepo, CategoryRepository categoryRepo) {
        this.requestRepo = requestRepo;
        this.categoryRepo = categoryRepo;
    }

    @GetMapping("/browse")
    public String browse(@RequestParam(value = "cat", required = false) Long categoryId,
                         Model model) {
        List<ServiceRequest> requests = (categoryId == null)
                ? requestRepo.findAllByStatusOrderByCreatedAtDesc(RequestStatus.OPEN)
                : requestRepo.findAllByStatusAndCategory_IdOrderByCreatedAtDesc(RequestStatus.OPEN, categoryId);

        model.addAttribute("requests", requests);
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("selectedCat", categoryId);
        return "browse/list";
    }
}
