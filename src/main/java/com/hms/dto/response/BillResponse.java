package com.hms.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.hms.enums.PaymentMethod;
import com.hms.enums.PaymentStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Response DTO containing hospital bill details")
public class BillResponse {

	@Schema(description = "Unique bill ID", example = "1")
	private Long id;

	@Schema(description = "ID of the patient", example = "1")
	private Long patientId;

	@Schema(description = "Name of the patient", example = "Rahul Sharma")
	private String patientName;

	@Schema(description = "ID of the associated appointment", example = "2")
	private Long appointmentId;

	@Schema(description = "Total bill amount", example = "1500.00")
	private BigDecimal amount;

	@Schema(description = "Date when the bill was generated", example = "2026-12-30")
	private LocalDate billDate;

	@Schema(description = "Current payment status", example = "PENDING")
	private PaymentStatus status;

	@Schema(description = "Payment method used", example = "UPI")
	private PaymentMethod paymentMethod;
}
