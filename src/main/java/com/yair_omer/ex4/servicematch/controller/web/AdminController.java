package com.yair_omer.ex4.servicematch.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    @GetMapping("/admin/ping")
    public String adminPing() {
        return "admin/ping"; // נטען תבנית: src/main/resources/templates/admin/ping.html
    }
}
