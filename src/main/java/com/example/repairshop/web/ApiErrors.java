package com.example.repairshop.web;

import com.example.repairshop.domain.RepairException;
import com.example.repairshop.web.ReportController.ReportNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;

@RestControllerAdvice
class ApiErrors extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiErrors.class);

    @ExceptionHandler(RepairException.class)
    ProblemDetail handleRepairError(RepairException exception) {
        HttpStatus status = switch (exception.code()) {
            case INVALID_REQUEST -> HttpStatus.BAD_REQUEST;
            case TICKET_NOT_FOUND, TECHNICIAN_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case INVALID_TRANSITION -> HttpStatus.CONFLICT;
        };
        return problem(status, exception.code().name(), exception.getMessage());
    }

    @ExceptionHandler(ReportNotFoundException.class)
    ProblemDetail handleMissingReport() {
        return problem(HttpStatus.NOT_FOUND, "REPORT_NOT_FOUND", "Publish a CSV report first");
    }

    @ExceptionHandler(IOException.class)
    ProblemDetail handleReportFailure(IOException exception) {
        log.error("Failed to access the workload CSV", exception);
        String detail = exception instanceof AtomicMoveNotSupportedException
                ? "The report directory does not support atomic file moves"
                : "Could not read or publish the workload CSV";
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "REPORT_EXPORT_FAILED", detail);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail body = problem(status, "INVALID_REQUEST", "Invalid JSON or field value");
        return handleExceptionInternal(exception, body, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> createResponseEntity(Object body, HttpHeaders headers,
                                                          HttpStatusCode status, WebRequest request) {
        if (body instanceof ProblemDetail problem && problem.getProperties() == null) {
            problem.setProperty("code", status.value() == 400 ? "INVALID_REQUEST" : "HTTP_ERROR");
        }
        return super.createResponseEntity(body, headers, status, request);
    }

    private static ProblemDetail problem(HttpStatusCode status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty("code", code);
        return problem;
    }
}
