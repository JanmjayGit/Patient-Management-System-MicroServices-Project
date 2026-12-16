package com.pm.appointmentservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AppointmentNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleAppointmentNotFoundException(AppointmentNotFoundException e){
        log.warn("appointment not found {}", e.getMessage());
        Map<String, String> error = new HashMap<>();
        error.put("message", "appoint not found");
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(AppointmentAlreadyExistsException.class)
    public ResponseEntity<Map<String, String>> handleAppointmentAlreadyExistsException(AppointmentAlreadyExistsException e){
        log.warn("appointment already exixts {}", e.getMessage());
        Map<String, String> error = new HashMap<>();
        error.put("message", "appoint already exists");
        return ResponseEntity.badRequest().body(error);
    }
}
