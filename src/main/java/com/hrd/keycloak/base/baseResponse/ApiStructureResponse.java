package com.hrd.keycloak.base.baseResponse;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import org.springframework.http.HttpStatus;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiStructureResponse<T> {
  private String message;
  private T payload;
  private HttpStatus status;
  private Instant timestamp;
}
