package com.example.resolveTask;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class HttpGlobalErrorController extends ResponseEntityExceptionHandler {

    @ExceptionHandler(HttpClientErrorException.class)
    public ResponseEntity<HashMap<String, String>> handleNotFound(HttpClientErrorException ex) {
        HashMap<String, String> errors = new HashMap<>();
        errors.put("message", ex.getMessage());
        errors.put("status", ex.getStatusCode().toString());
        return new ResponseEntity<>(errors, HttpStatus.NOT_FOUND);
    }
}
