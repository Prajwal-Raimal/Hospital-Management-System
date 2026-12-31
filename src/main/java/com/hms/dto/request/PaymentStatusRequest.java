package com.hms.dto.request;

import com.hms.enums.PaymentStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Request DTO for updating bill payment status")
public class PaymentStatusRequest {

	@Schema(description = "New payment status", example = "PAID")
	@NotNull(message = "Payment status is required")
	private PaymentStatus status;
}
