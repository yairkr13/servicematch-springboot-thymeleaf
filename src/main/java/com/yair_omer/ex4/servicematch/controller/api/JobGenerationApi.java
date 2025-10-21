package com.yair_omer.ex4.servicematch.controller.api;

import com.yair_omer.ex4.servicematch.dto.JobGenerationRequestDto;
import com.yair_omer.ex4.servicematch.dto.JobGenerationResponseDto;
import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import com.yair_omer.ex4.servicematch.service.JobGenerationService;
import com.yair_omer.ex4.servicematch.service.RateLimitService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class JobGenerationApi {

    private static final Logger logger = LoggerFactory.getLogger(JobGenerationApi.class);

    private final JobGenerationService jobGenerationService;
    private final RateLimitService rateLimitService;
    private final UserRepository userRepository;

    public JobGenerationApi(JobGenerationService jobGenerationService,
                            RateLimitService rateLimitService,
                            UserRepository userRepository) {
        this.jobGenerationService = jobGenerationService;
        this.rateLimitService = rateLimitService;
        this.userRepository = userRepository;
    }

    @PostMapping("/api/job-gen")
    public ResponseEntity<JobGenerationResponseDto> generateJobDescription(
            @AuthenticationPrincipal UserDetails user,
            @RequestBody JobGenerationRequestDto request) {

        String username = user != null ? user.getUsername() : "anonymous";
        logger.info("Received job generation request from user: {}, title: {}", username, request != null ? request.getTitle() : "null");

        try {
            // Premium check
            User userEntity = userRepository.findByEmailIgnoreCase(username).orElse(null);
            boolean isPremium = userEntity != null && userEntity.getIsPro() != null && userEntity.getIsPro();

            if (!isPremium) {
                logger.warn("Non-premium user {} attempted to use AI generation", username);
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(JobGenerationResponseDto.error("PREMIUM_REQUIRED"));
            }

            // Rate limit check
            if (!rateLimitService.isAllowed(username)) {
                long secondsUntilNext = rateLimitService.getSecondsUntilNextAllowed(username);
                logger.warn("Rate limit exceeded for user {}, retry in {} seconds", username, secondsUntilNext);
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                        .body(JobGenerationResponseDto.error(
                                "Rate limit exceeded. Try again in " + secondsUntilNext + " seconds.<br>" +
                                        "(Usage Limit: 1 request per minute, 5 per hour)"
                        ));
            }

            // Call the service
            JobGenerationService.JobGenerationResult result =
                    jobGenerationService.generateJobDescription(request.getTitle());

            logger.info("Job description generated for user: {}, fromCache: {}", username, result.isFromCache());
            return ResponseEntity.ok(JobGenerationResponseDto.success(result.getDescription(), result.isFromCache()));

        } catch (JobGenerationService.ValidationException e) {
            return ResponseEntity.badRequest()
                    .body(JobGenerationResponseDto.error(e.getMessage()));
        } catch (JobGenerationService.NetworkException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(JobGenerationResponseDto.error(e.getMessage()));
        } catch (JobGenerationService.ApiKeyException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(JobGenerationResponseDto.error(e.getMessage()));
        } catch (JobGenerationService.ApiQuotaException e) {
            logger.warn("API quota exceeded for user {}: {}", username, e.getMessage());
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(JobGenerationResponseDto.error(e.getMessage()));
        } catch (JobGenerationService.InvalidResponseException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(JobGenerationResponseDto.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(JobGenerationResponseDto.error("Unexpected error: " + e.getMessage()));
        }
    }
}
