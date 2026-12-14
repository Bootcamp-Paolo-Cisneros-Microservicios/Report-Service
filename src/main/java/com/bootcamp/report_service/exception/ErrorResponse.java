package com.bootcamp.report_service.exception;

import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;

public record ErrorResponse(int status, String message, LocalDateTime timestamp) {
}
