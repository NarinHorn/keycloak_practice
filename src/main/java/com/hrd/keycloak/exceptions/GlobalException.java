package com.hrd.keycloak.exceptions;

import com.hrd.keycloak.exceptions.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.net.URI;
import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.*;

/** Developed by ChhornSeyha Date: 22/09/2025 */
@ControllerAdvice
public class GlobalException {

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleResourceNotFoundException(
      ResourceNotFoundException ex, WebRequest request) {

    final HttpStatus status = HttpStatus.NOT_FOUND;

    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .status(status.value()) // .value() gets the integer code (404)
            .error(status.getReasonPhrase()) // .getReasonPhrase() gets the text ("Not Found")
            .message(ex.getMessage())
            .path(request.getDescription(false).replace("uri=", ""))
            .build();

    // ✅ OPTIMIZED: Using ResponseEntity's static helper for a cleaner return.
    return new ResponseEntity<>(errorResponse, status);
  }

  // -- Handle validation errors for @RequestBody
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ProblemDetail handleBodyValidationException(
      MethodArgumentNotValidException ex, HttpServletRequest request) {
    Map<String, Map<String, Object>> errorMap = new LinkedHashMap<>();

    for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
      String field = fieldError.getField();
      if (!errorMap.containsKey(field)) {
        Map<String, Object> error = new HashMap<>();
        error.put("field", field);
        error.put("rejectedValue", fieldError.getRejectedValue());
        error.put("message", fieldError.getDefaultMessage());
        errorMap.put(field, error);
      }
    }

    List<Map<String, Object>> errors = new ArrayList<>(errorMap.values());

    ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
    problemDetail.setTitle("Validation Failed (Request Body)");
    problemDetail.setType(URI.create("/errors/validation/body"));
    problemDetail.setDetail("Some fields failed validation");
    problemDetail.setProperty("errors", errors);
    addStandardMetadata(problemDetail, request);
    return problemDetail;
  }

  // -- Handle validation errors for @RequestParam, @PathVariable
  @ExceptionHandler(HandlerMethodValidationException.class)
  public ProblemDetail handleMethodValidationException(
      HandlerMethodValidationException ex, HttpServletRequest request) {
    List<Map<String, String>> errors = new ArrayList<>();

    for (MessageSourceResolvable error : ex.getAllErrors()) {
      Map<String, String> errorDetails = new HashMap<>();
      errorDetails.put(
          "message", Objects.requireNonNullElse(error.getDefaultMessage(), "Validation error"));
      errorDetails.put("code", Arrays.toString(error.getCodes()));
      errors.add(errorDetails);
    }

    ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
    problemDetail.setTitle("Validation Failed (Request Param/Path)");
    problemDetail.setType(URI.create("/errors/validation/method"));
    problemDetail.setDetail("Method parameter validation failed");
    problemDetail.setProperty("errors", errors);
    addStandardMetadata(problemDetail, request);
    return problemDetail;
  }

  // -- Handle unexpected errors (optional fallback)
  @ExceptionHandler(Exception.class)
  public ProblemDetail handleUnexpectedException(Exception ex, HttpServletRequest request) {
    ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
    problemDetail.setTitle("Internal Server Error");
    problemDetail.setType(URI.create("/errors/internal-server"));
    problemDetail.setDetail(ex.getMessage());
    addStandardMetadata(problemDetail, request);
    return problemDetail;
  }

  // -- Add standard fields to every response
  private void addStandardMetadata(ProblemDetail problemDetail, HttpServletRequest request) {
    problemDetail.setProperty("timestamp", LocalDateTime.now());
  }

  // Add this new handler for duplicate resources
  @ExceptionHandler(ResourceAlreadyExistsException.class)
  public ProblemDetail handleDuplicateResourceException(ResourceAlreadyExistsException ex) {
    ProblemDetail problemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    problemDetail.setTitle("Duplicate Resource");
    problemDetail.setType(URI.create("/errors/duplicate-resource"));
    addStandardMetadata(
        problemDetail, null); // You might need to adjust how you get the request path here
    return problemDetail;
  }

  //    handle form fetch too early
  @ExceptionHandler(CreationException.class)
  public ResponseEntity<ErrorResponse> handleUserCreationException(
      CreationException ex, WebRequest request) {

    final HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .status(status.value())
            .error(status.getReasonPhrase())
            .message(ex.getMessage())
            .path(request.getDescription(false).replace("uri=", ""))
            .build();

    return new ResponseEntity<>(errorResponse, status);
  }

  /** Handle EmailNotVerify exception globally */
  @ExceptionHandler(EmailNotVerify.class)
  public ResponseEntity<ErrorResponse> handleEmailNotVerify(
      EmailNotVerify ex, HttpServletRequest request) {
    ErrorResponse response =
        ErrorResponse.builder()
            .status(HttpStatus.BAD_REQUEST.value())
            .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
            .message(ex.getMessage())
            .path(request.getRequestURI())
            .build();
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(UnauthorizedException.class)
  public ResponseEntity<ErrorResponse> handleUnauthorizedException(
      UnauthorizedException ex, HttpServletRequest request) {
    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .status(HttpStatus.UNAUTHORIZED.value())
            .error("Unauthorized")
            .message(ex.getMessage())
            .path(request.getRequestURI())
            .build();
    return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
  }

  @ExceptionHandler(InvalidTokenException.class)
  public ResponseEntity<ErrorResponse> handleInvalidTokenException(
      InvalidTokenException ex, HttpServletRequest request) {
    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .status(HttpStatus.UNAUTHORIZED.value())
            .error("Unauthorized")
            .message(ex.getMessage())
            .path(request.getRequestURI())
            .build();
    return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ErrorResponse> handleAccessDeniedException(
      AccessDeniedException ex, HttpServletRequest request) {
    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .status(HttpStatus.FORBIDDEN.value())
            .error("Forbidden")
            .message("You do not have the required permissions to perform this action.")
            .path(request.getRequestURI())
            .build();
    return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
  }
}
