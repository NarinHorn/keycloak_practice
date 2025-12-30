package com.hrd.keycloak.exceptions.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/** Developed by ChhornSeyha Date: 22/09/2025 */
@Data
@Builder
@JsonInclude(
    JsonInclude.Include
        .NON_NULL) // This ensures that null fields are not included in the JSON response.
public class ErrorResponse {

  @Builder.Default private final LocalDateTime timestamp = LocalDateTime.now();
  private final int status;
  private final String error;
  private final String message;
  private final String path;
}
