package com.college.complaint.exception;

public class InvalidComplaintStatusException extends RuntimeException {
    public InvalidComplaintStatusException(String message) {
        super(message);
    }
}
