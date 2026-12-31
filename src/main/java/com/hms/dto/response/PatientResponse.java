package com.hms.dto.response;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Response DTO containing patient details")
public class PatientResponse {

	@Schema(description = "Unique patient ID", example = "1")
	private Long id;

	@Schema(description = "Full name of the patient", example = "Rahul Sharma")
	private String name;

	@Schema(description = "Gender of the patient", example = "Male")
	private String gender;

	@Schema(description = "Date of birth of the patient", example = "2002-05-15")
	private LocalDate dateOfBirth;

	@Schema(description = "Patient's 10-digit phone number", example = "9876543210")
	private String phone;

	@Schema(description = "Patient's email address", example = "rahul@gmail.com")
	private String email;

	@Schema(description = "Patient's residential address", example = "Wardha, Maharashtra")
	private String address;
}
