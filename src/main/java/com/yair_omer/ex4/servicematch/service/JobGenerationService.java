package com.yair_omer.ex4.servicematch.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yair_omer.ex4.servicematch.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CachePut;
import jakarta.annotation.PostConstruct;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class JobGenerationService {

    private static final Logger logger = LoggerFactory.getLogger(JobGenerationService.class);
    private static final int MAX_TITLE_LENGTH = 120;
    private static final int MAX_RETRIES = 3;
    private static final long INITIAL_BACKOFF_MS = 1000;

    @Value("${gemini.api.key}")
    private String geminiApiKey;
    
    @PostConstruct
    public void validateApiKey() {
        if (geminiApiKey == null || geminiApiKey.trim().isEmpty()) {
            logger.warn("Gemini API key is not configured");
        } else {
            logger.info("Gemini API key configured (length: {})", geminiApiKey.length());
        }
    }

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate;

    public JobGenerationService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public JobGenerationResult generateJobDescription(String title) {
        try {
            // 1. Validate Input
            String validatedTitle = validateAndSanitizeTitle(title);
            
            // 2. Normalize and Build Cache Key
            String normalizedTitle = normalizeTitle(validatedTitle);
            
            // 3. Check Cache
            String cachedResult = getCachedDescription(normalizedTitle);
            if (cachedResult != null) {
                return new JobGenerationResult(cachedResult, true);
            }
            
            // 4. Build Prompt
            String prompt = buildPrompt(validatedTitle);
            
            // 5. Call Gemini API with retries
            String geminiResponse = callGeminiApiWithRetries(prompt);
            
            // 6. Parse and Validate Response
            JobDescriptionDto jobDescription = parseAndValidateResponse(geminiResponse);
            
            // 7. Convert to readable text and cache
            String readableDescription = jobDescription.toReadableDescription();
            cacheDescription(normalizedTitle, readableDescription);
            
            return new JobGenerationResult(readableDescription, false);
            
        } catch (ValidationException e) {
            logger.warn("Input validation failed: {}", e.getMessage());
            throw e;
        } catch (NetworkException | ApiKeyException | ApiQuotaException | InvalidResponseException e) {
            // Re-throw our specific exceptions as-is
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error generating job description", e);
            throw new RuntimeException("Failed to generate job description: " + e.getMessage());
        }
    }

    private String validateAndSanitizeTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException("Title is required");
        }
        
        String sanitized = title.trim().replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "");
        
        if (sanitized.length() > MAX_TITLE_LENGTH) {
            throw new ValidationException("Title must be " + MAX_TITLE_LENGTH + " characters or less");
        }
        
        // Block suspicious input (basic prompt injection detection)
        String lower = sanitized.toLowerCase();
        if (lower.contains("ignore") && (lower.contains("instruction") || lower.contains("prompt")) ||
            lower.contains("system") && lower.contains("role") ||
            lower.contains("```") || lower.contains("<script") || lower.contains("javascript:")) {
            throw new ValidationException("Invalid title content detected");
        }
        
        return sanitized;
    }

    private String normalizeTitle(String title) {
        return title.toLowerCase().trim().replaceAll("\\s+", " ");
    }

    private String generateCacheKey(String normalizedTitle) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(normalizedTitle.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    @Cacheable(value = "jobDescriptions", key = "#normalizedTitle")
    public String getCachedDescription(String normalizedTitle) {
        return null; // Spring will handle caching - this will only be called if not in cache
    }

    // This method will put the result in cache when called
    @org.springframework.cache.annotation.CachePut(value = "jobDescriptions", key = "#normalizedTitle")
    public String cacheDescription(String normalizedTitle, String description) {
        return description;
    }

    private String buildPrompt(String title) {
        return String.format(
            "Generate a professional and concise help between friends description for the title: \"%s\".\n" +
            "1) Detect the language of the title.\n" +
            "2) Return the response strictly in that same language.\n" +
            "3) Output strictly as JSON with these keys ONLY:\n" +
            "\"title\" (string),\n" +
            "\"summary\" (string),\n" +
            "\"responsibilities\" (array of 3-4 strings),\n" +
            "\"requirements\" (array of 3-4 strings),\n" +
            "\"nice_to_have\" (array of 2-3 strings),\n" +
            "\"section_headers\" (object with keys: \"responsibilities\", \"requirements\", \"nice_to_have\" - each containing the section title translated to the detected language).\n" +
            "Do not include any text outside the JSON.",
            title
        );
    }

    private String callGeminiApiWithRetries(String prompt) {
        Exception lastException = null;
        
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                return callGeminiApi(prompt);
            } catch (HttpClientErrorException e) {
                if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                    lastException = e;
                    if (attempt < MAX_RETRIES) {
                        waitWithBackoff(attempt);
                        continue;
                    }
                    throw new ApiQuotaException("AI service quota exceeded. Please try again later.");
                } else if (e.getStatusCode() == HttpStatus.UNAUTHORIZED || e.getStatusCode() == HttpStatus.FORBIDDEN) {
                    throw new ApiKeyException("AI service authentication failed. Please contact support.");
                }
                throw new NetworkException("AI service request failed with status " + e.getStatusCode() + ". Please try again later.");
            } catch (HttpServerErrorException e) {
                lastException = e;
                if (attempt < MAX_RETRIES) {
                    waitWithBackoff(attempt);
                    continue;
                }
                throw new NetworkException("AI service is temporarily unavailable. Please try again later.");
            } catch (ResourceAccessException e) {
                lastException = e;
                if (attempt < MAX_RETRIES) {
                    waitWithBackoff(attempt);
                    continue;
                }
                throw new NetworkException("Network connection failed. Please check your internet connection and try again.");
            }
        }
        
        if (lastException instanceof HttpClientErrorException) {
            HttpClientErrorException httpError = (HttpClientErrorException) lastException;
            if (httpError.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                throw new ApiQuotaException("AI service quota exceeded. Please try again later.");
            }
        }
        throw new NetworkException("AI service is unreachable after multiple attempts. Please try again later.");
    }

    private String callGeminiApi(String prompt) {
        logger.debug("Calling Gemini API for job description generation");
        
        // Clean the API key - remove any extra characters
        String cleanApiKey = geminiApiKey != null ? geminiApiKey.trim() : "";
        if (cleanApiKey.endsWith("I") && cleanApiKey.length() == 40) {
            cleanApiKey = cleanApiKey.substring(0, 39);
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("x-goog-api-key", cleanApiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        GeminiRequestDto request = new GeminiRequestDto(prompt);
        HttpEntity<GeminiRequestDto> entity = new HttpEntity<>(request, headers);
        
        try {
            ResponseEntity<GeminiResponseDto> response = restTemplate.exchange(
                geminiApiUrl, HttpMethod.POST, entity, GeminiResponseDto.class);
            
            logger.debug("Gemini API response received successfully");
            
            if (response.getBody() == null || 
                response.getBody().getCandidates() == null || 
                response.getBody().getCandidates().isEmpty()) {
                throw new InvalidResponseException("AI service returned empty response. Please try again.");
            }
            
            String result = response.getBody().getCandidates().get(0).getContent().getParts().get(0).getText();
            return result;
            
        } catch (HttpClientErrorException e) {
            logger.error("Gemini API HTTP Client Error: Status={}, Body={}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new ApiKeyException("AI service authentication failed. Please contact support.");
        } catch (HttpServerErrorException e) {
            logger.error("Gemini API HTTP Server Error: Status={}, Body={}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new NetworkException("AI service server error. Please try again later.");
        } catch (Exception e) {
            logger.error("Gemini API call failed with error: {}", e.getMessage(), e);
            throw e;
        }
    }

    private void waitWithBackoff(int attempt) {
        try {
            long waitTime = INITIAL_BACKOFF_MS * (long) Math.pow(2, attempt - 1);
            Thread.sleep(waitTime);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted during backoff wait", e);
        }
    }

    private JobDescriptionDto parseAndValidateResponse(String responseText) {
        try {
            // Try direct JSON parsing first
            return parseJson(responseText);
        } catch (JsonProcessingException e) {
            // Try extracting JSON block
            String extractedJson = extractJsonBlock(responseText);
            if (extractedJson != null) {
                try {
                    return parseJson(extractedJson);
                } catch (JsonProcessingException ex) {
                    logger.warn("Failed to parse extracted JSON block", ex);
                }
            }
            throw new InvalidResponseException("AI service returned invalid response format. Please try again.");
        }
    }

    private JobDescriptionDto parseJson(String json) throws JsonProcessingException {
        JobDescriptionDto dto = objectMapper.readValue(json, JobDescriptionDto.class);
        validateJobDescription(dto);
        return dto;
    }

    private String extractJsonBlock(String text) {
        Pattern pattern = Pattern.compile("\\{[^{}]*(?:\\{[^{}]*\\}[^{}]*)*\\}", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group();
        }
        return null;
    }

    private void validateJobDescription(JobDescriptionDto dto) {
        if (dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
            throw new InvalidResponseException("AI service returned incomplete response (missing title). Please try again.");
        }
        if (dto.getSummary() == null || dto.getSummary().trim().isEmpty()) {
            throw new InvalidResponseException("AI service returned incomplete response (missing summary). Please try again.");
        }
        if (dto.getResponsibilities() == null || dto.getResponsibilities().size() < 3 || dto.getResponsibilities().size() > 4) {
            throw new InvalidResponseException("AI service returned incomplete response (invalid responsibilities). Please try again.");
        }
        if (dto.getRequirements() == null || dto.getRequirements().size() < 3 || dto.getRequirements().size() > 4) {
            throw new InvalidResponseException("AI service returned incomplete response (invalid requirements). Please try again.");
        }
        if (dto.getNice_to_have() == null || dto.getNice_to_have().size() < 2 || dto.getNice_to_have().size() > 3) {
            throw new InvalidResponseException("AI service returned incomplete response (invalid nice-to-have items). Please try again.");
        }
        // Note: section_headers is optional - if missing, we'll use English defaults
    }

    public static class JobGenerationResult {
        private final String description;
        private final boolean fromCache;

        public JobGenerationResult(String description, boolean fromCache) {
            this.description = description;
            this.fromCache = fromCache;
        }

        public String getDescription() {
            return description;
        }

        public boolean isFromCache() {
            return fromCache;
        }
    }

    public static class ValidationException extends RuntimeException {
        public ValidationException(String message) {
            super(message);
        }
    }

    public static class NetworkException extends RuntimeException {
        public NetworkException(String message) {
            super(message);
        }
    }

    public static class ApiKeyException extends RuntimeException {
        public ApiKeyException(String message) {
            super(message);
        }
    }

    public static class ApiQuotaException extends RuntimeException {
        public ApiQuotaException(String message) {
            super(message);
        }
    }

    public static class InvalidResponseException extends RuntimeException {
        public InvalidResponseException(String message) {
            super(message);
        }
    }
}