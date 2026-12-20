package com.example.hotel.controller;

import com.example.hotel.exception.InvalidBookingDatesException;
import com.example.hotel.exception.InvalidBookingException;
import com.example.hotel.exception.ResourceNotFoundException;
import com.example.hotel.exception.RoomUnavailableException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice(annotations = Controller.class)
public class GlobalExceptionHandler {

    @ExceptionHandler({
            InvalidBookingDatesException.class,
            InvalidBookingException.class,
            RoomUnavailableException.class
    })
    public ModelAndView handleInvalidRequest(RuntimeException exception) {
        return errorPage(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleNotFound(ResourceNotFoundException exception) {
        return errorPage(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    private ModelAndView errorPage(HttpStatus status, String message) {
        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("status", status.value());
        modelAndView.addObject("errorMessage", message);
        modelAndView.setStatus(status);
        return modelAndView;
    }
}
