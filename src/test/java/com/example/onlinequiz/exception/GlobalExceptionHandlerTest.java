package com.example.onlinequiz.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for GlobalExceptionHandler.
 */
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private HttpServletRequest mockRequest;
    private Model model;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        mockRequest = mock(HttpServletRequest.class);
        model = new ExtendedModelMap();
        when(mockRequest.getRequestURI()).thenReturn("/test-uri");
    }

    @Test
    void handleNotFound_shouldReturnErrorCustomAndSetModelAttributes() {
        NoSuchElementException ex = new NoSuchElementException("Item not found");

        String view = handler.handleNotFound(ex, mockRequest, model);

        assertEquals("error-custom", view);
        assertEquals(404, model.getAttribute("status"));
        assertEquals("Resource Not Found", model.getAttribute("error"));
        assertEquals("Item not found", model.getAttribute("message"));
        assertEquals("/test-uri", model.getAttribute("path"));
    }

    @Test
    void handleValidationError_shouldAggregateFieldErrorsAndReturnErrorCustom() {
        // Mock binding result with field errors
        BindingResult bindingResult = mock(BindingResult.class);
        List<FieldError> errors = List.of(
                new FieldError("obj", "email", "must not be blank"),
                new FieldError("obj", "password", "too short"));
        when(bindingResult.getFieldErrors()).thenReturn(errors);

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        String view = handler.handleValidationError(ex, mockRequest, model);

        assertEquals("error-custom", view);
        assertEquals(400, model.getAttribute("status"));
        assertEquals("Validation Error", model.getAttribute("error"));

        String msg = (String) model.getAttribute("message");
        assertTrue(msg.contains("email"));
        assertTrue(msg.contains("password"));
        assertEquals("/test-uri", model.getAttribute("path"));
    }

    @Test
    void handle404_shouldReturnCustomErrorPage() {
        NoHandlerFoundException ex = new NoHandlerFoundException("GET", "/missing", null);

        String view = handler.handle404(ex, mockRequest, model);

        assertEquals("error-custom", view);
        assertEquals(404, model.getAttribute("status"));
        assertEquals("Page Not Found", model.getAttribute("error"));
        assertTrue(((String) model.getAttribute("message")).contains("does not exist"));
        assertEquals("/test-uri", model.getAttribute("path"));
    }

    @Test
    void handleAll_shouldReturn500ErrorCustomPage() {
        Exception ex = new Exception("Something went wrong");

        String view = handler.handleAll(ex, mockRequest, model);

        assertEquals("error-custom", view);
        assertEquals(500, model.getAttribute("status"));
        assertEquals("Internal Server Error", model.getAttribute("error"));
        assertEquals("Something went wrong", model.getAttribute("message"));
        assertEquals("/test-uri", model.getAttribute("path"));
    }
}
