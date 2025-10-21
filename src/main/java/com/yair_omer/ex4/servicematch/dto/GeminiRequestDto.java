package com.yair_omer.ex4.servicematch.dto;

import java.util.List;

public class GeminiRequestDto {
    private List<Content> contents;

    public GeminiRequestDto() {}

    public GeminiRequestDto(String text) {
        this.contents = List.of(new Content(List.of(new Part(text))));
    }

    public List<Content> getContents() {
        return contents;
    }

    public void setContents(List<Content> contents) {
        this.contents = contents;
    }

    public static class Content {
        private List<Part> parts;

        public Content() {}

        public Content(List<Part> parts) {
            this.parts = parts;
        }

        public List<Part> getParts() {
            return parts;
        }

        public void setParts(List<Part> parts) {
            this.parts = parts;
        }
    }

    public static class Part {
        private String text;

        public Part() {}

        public Part(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }
    }
}