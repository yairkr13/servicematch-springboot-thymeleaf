package com.yair_omer.ex4.servicematch.dto;

public class JobGenerationRequestDto {
    private String title;

    public JobGenerationRequestDto() {}

    public JobGenerationRequestDto(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}