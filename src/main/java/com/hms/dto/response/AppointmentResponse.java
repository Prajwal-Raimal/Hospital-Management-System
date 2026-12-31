package com.hms.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;

import com.hms.enums.AppointmentStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Response DTO containing appointment details")
public class AppointmentResponse {

	@Schema(description = "Unique appointment ID", example = "1")
	private Long id;

	@Schema(description = "ID of the patient", example = "1")
	private Long patientId;

	@Schema(description = "Name of the patient", example = "Rahul Sharma")
	private String patientName;

	@Schema(description = "ID of the doctor", example = "2")
	private Long doctorId;

	@Schema(description = "Name of the doctor", example = "Dr. Amit Patil")
	private String doctorName;

	@Schema(description = "Medical speciality of the doctor", example = "Cardiology")
	private String doctorSpeciality;

	@Schema(description = "Date of the appointment", example = "2027-01-15")
	private LocalDate appointmentDate;

	@Schema(description = "Time of the appointment", example = "10:30:00")
	private LocalTime appointmentTime;

	@Schema(description = "Current status of the appointment", example = "CONFIRMED")
	private AppointmentStatus status;

	@Schema(description = "Reason for the appointment", example = "Regular health checkup")
	private String reason;
}
