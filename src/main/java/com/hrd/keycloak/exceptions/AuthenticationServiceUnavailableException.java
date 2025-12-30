package com.hrd.keycloak.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Developed by ChhornSeyha Date: 26/09/2025 */
@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class AuthenticationServiceUnavailableException extends RuntimeException {
  public AuthenticationServiceUnavailableException(String ms) {
    super(ms);
  }
}
