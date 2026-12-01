package com.sportradar.scoreboard.rest;

import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleInvalidRequest(IllegalArgumentException exception) {
        return problem(HttpStatus.BAD_REQUEST, exception);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail handleUnknownMatch(NoSuchElementException exception) {
        return problem(HttpStatus.NOT_FOUND, exception);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail handleFinishedMatch(IllegalStateException exception) {
        return problem(HttpStatus.CONFLICT, exception);
    }

    private static ProblemDetail problem(HttpStatus status, RuntimeException exception) {
        return ProblemDetail.forStatusAndDetail(status, exception.getMessage());
    }
}
