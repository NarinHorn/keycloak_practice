package com.hrd.keycloak.exceptions.helper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrd.keycloak.exceptions.response.ErrorResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Developed by ChhornSeyha Date: 09/10/2025 */
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {
  private final ObjectMapper objectMapper;

  public CustomAccessDeniedHandler(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  @Override
  public void handle(
      HttpServletRequest request,
      HttpServletResponse response,
      AccessDeniedException accessDeniedException)
      throws IOException, ServletException {
    // Build the custom error response
    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .status(HttpServletResponse.SC_FORBIDDEN)
            .error("Forbidden")
            .message("You do not have permission to access this resource.")
            .path(request.getRequestURI())
            .build();

    // Set response headers
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setStatus(HttpServletResponse.SC_FORBIDDEN);

    // Write the JSON response
    response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
  }
}
