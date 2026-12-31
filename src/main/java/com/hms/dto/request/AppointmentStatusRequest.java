package com.hms.dto.request;

import com.hms.enums.AppointmentStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Request DTO for updating appointment status")
public class AppointmentStatusRequest {

	@Schema(description = "New status of the appointment", example = "CONFIRMED")
	@NotNull(message = "Appointment status is required")
	private AppointmentStatus status;
}
