package com.hms.dto.request;

import java.math.BigDecimal;

import com.hms.enums.PaymentMethod;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Request DTO for creating a hospital bill")
public class BillRequest {

	@Schema(description = "ID of the patient", example = "1")
	@NotNull(message = "Patient ID is required")
	@Positive(message = "Patient ID must be positive")
	private Long patientId;

	@Schema(description = "ID of the appointment", example = "1")
	@NotNull(message = "Appointment ID is required")
	@Positive(message = "Appointment ID must be positive")
	private Long appointmentId;

	@Schema(description = "Total bill amount", example = "1500.00")
	@NotNull(message = "Bill amount is required")
	@DecimalMin(value = "0.0", inclusive = false, message = "Bill amount must be greater than zero")
	private BigDecimal amount;

	@Schema(description = "Payment method used for the bill", example = "UPI")
	@NotNull(message = "Payment method is required")
	private PaymentMethod paymentMethod;
}
