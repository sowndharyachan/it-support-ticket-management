
package com.cisco.training.ticket.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void notFoundShouldReturn404() {
        TicketNotFoundException exception =
                new TicketNotFoundException(100L);

        ResponseEntity<Map<String, String>> response =
                handler.notFound(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(exception.getMessage(),
                response.getBody().get("error"));
    }

    @Test
    void validationShouldReturn400WithFieldErrors() {
        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        BindingResult bindingResult = mock(BindingResult.class);

        FieldError titleError =
                new FieldError("ticket", "title", "Title is required");

        FieldError emailError =
                new FieldError("ticket", "requesterEmail",
                        "Enter a valid requester email");

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors())
                .thenReturn(List.of(titleError, emailError));

        ResponseEntity<Map<String, String>> response =
                handler.validation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals("Title is required",
                response.getBody().get("title"));
        assertEquals("Enter a valid requester email",
                response.getBody().get("requesterEmail"));
    }

    @Test
    void validationShouldKeepFirstErrorForDuplicateField() {
        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        BindingResult bindingResult = mock(BindingResult.class);

        FieldError firstError =
                new FieldError("ticket", "title", "Title is required");

        FieldError secondError =
                new FieldError("ticket", "title",
                        "Title must be between 5 and 120 characters");

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors())
                .thenReturn(List.of(firstError, secondError));

        ResponseEntity<Map<String, String>> response =
                handler.validation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Title is required",
                response.getBody().get("title"));
    }

    @Test
    void validationShouldReturnEmptyMapWhenNoFieldErrors() {
        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        BindingResult bindingResult = mock(BindingResult.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of());

        ResponseEntity<Map<String, String>> response =
                handler.validation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void badRequestShouldReturn400() {
        IllegalArgumentException exception =
                new IllegalArgumentException("Duplicate ticket");

        ResponseEntity<Map<String, String>> response =
                handler.badRequest(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Duplicate ticket",
                response.getBody().get("error"));
    }
}
