package com.yair_omer.ex4.servicematch.exception;

public class RequestLimitExceededException extends RuntimeException {
    
    public RequestLimitExceededException(String message) {
        super(message);
    }
    

}