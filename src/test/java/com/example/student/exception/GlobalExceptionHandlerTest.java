package com.example.student.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    @Test
    void catchEntityNotFoundException_returns404() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ResponseEntity<AppError> response =
                handler.catchEntityNotFoundException(new EntityNotFoundException("Student not found"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getStatusCode());
        assertEquals("Student not found", response.getBody().getMessage());
    }

}
