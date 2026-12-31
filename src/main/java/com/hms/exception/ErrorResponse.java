package com.hms.exception;

import java.time.LocalDateTime;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ErrorResponse {

	private LocalDateTime timestamp;

	private int status;

	private String error;

	private String message;

	private Map<String, String> validationErrors;

}
