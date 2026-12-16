package com.college.complaint.exception;

public class ComplaintNotFoundException extends ResourceNotFoundException {
    public ComplaintNotFoundException(String message) {
        super(message);
    }
}
