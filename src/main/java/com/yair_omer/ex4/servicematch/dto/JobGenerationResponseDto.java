package com.yair_omer.ex4.servicematch.dto;

public class JobGenerationResponseDto {
    private String data;
    private String error;
    private boolean fromCache;

    public JobGenerationResponseDto() {}

    public JobGenerationResponseDto(String data) {
        this.data = data;
    }

    public static JobGenerationResponseDto success(String data, boolean fromCache) {
        JobGenerationResponseDto response = new JobGenerationResponseDto();
        response.setData(data);
        response.setFromCache(fromCache);
        return response;
    }

    public static JobGenerationResponseDto error(String error) {
        JobGenerationResponseDto response = new JobGenerationResponseDto();
        response.setError(error);
        return response;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public boolean isFromCache() {
        return fromCache;
    }

    public void setFromCache(boolean fromCache) {
        this.fromCache = fromCache;
    }
}