package com.yair_omer.ex4.servicematch.dto;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class ServiceRequestDTO {

    @NotBlank
    @Size(max = 120)
    private String title;

    @NotBlank
    @Size(max = 2000)
    private String description;

    @NotNull
    private Long categoryId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate desiredDate;

    // --- getters & setters ---
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = (title == null ? null : title.trim()); }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = (description == null ? null : description.trim()); }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public LocalDate getDesiredDate() { return desiredDate; }
    public void setDesiredDate(LocalDate desiredDate) { this.desiredDate = desiredDate; }
}
