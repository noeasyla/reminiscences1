package com.memoryjournal.memoryservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidMoodException extends RuntimeException {
    
    public InvalidMoodException(String mood) {
        super("Invalid mood value: " + mood + ". Valid values are: HAPPY, SAD, NEUTRAL, EXCITED, etc.");
    }
    
    public InvalidMoodException(String message, Throwable cause) {
        super(message, cause);
    }
}