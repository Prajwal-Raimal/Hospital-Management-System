package com.hms.dto.request;

import java.math.BigDecimal;

import com.hms.enums.PaymentMethod;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Request DTO for updating bill details")
public class BillUpdateRequest {

	@Schema(description = "Updated bill amount", example = "2000.00")
	@NotNull(message = "Bill amount is required")
	@DecimalMin(value = "0.0", inclusive = false, message = "Bill amount must be greater than zero")
	private BigDecimal amount;

	@Schema(description = "Updated payment method", example = "CARD")
	@NotNull(message = "Payment method is required")
	private PaymentMethod paymentMethod;
}
