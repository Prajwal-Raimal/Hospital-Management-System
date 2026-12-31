package com.hms.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Request DTO for creating or updating an appointment")
public class AppointmentRequest {

	@Schema(description = "ID of the patient", example = "1")
	@NotNull(message = "Patient ID is required")
	@Positive(message = "Patient ID must be positive")
	private Long patientId;

	@Schema(description = "ID of the doctor", example = "2")
	@NotNull(message = "Doctor ID is required")
	@Positive(message = "Doctor ID must be positive")
	private Long doctorId;

	@Schema(description = "Date of the appointment", example = "2027-01-15")
	@NotNull(message = "Appointment date is required")
	@FutureOrPresent(message = "Appointment date cannot be in the past")
	private LocalDate appointmentDate;

	@Schema(description = "Time of the appointment", example = "10:30:00")
	@NotNull(message = "Appointment time is required")
	private LocalTime appointmentTime;

	@Schema(description = "Reason for the appointment", example = "Regular health checkup")
	@NotBlank(message = "Appointment reason is required")
	@Size(min = 3, max = 255, message = "Reason must be between 3 and 255 characters")
	private String reason;
}
