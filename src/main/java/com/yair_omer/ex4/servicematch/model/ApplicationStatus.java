package com.yair_omer.ex4.servicematch.model;

public enum ApplicationStatus {
    PENDING,    // Provider applied, waiting for seeker approval
    APPROVED,   // Seeker approved this provider for the job
    REJECTED    // Seeker rejected this application
}