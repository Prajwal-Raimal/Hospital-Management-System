package com.hms.dto.request;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Request DTO for creating or updating patient details")
public class PatientRequest {

	@Schema(description = "Full name of the patient", example = "Rahul Sharma")
	@NotBlank(message = "Patient name is required")
	@Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters")
	private String name;

	@Schema(description = "Gender of the patient", example = "Male", allowableValues = { "Male", "Female", "Other" })
	@NotBlank(message = "Gender is required")
	@Pattern(regexp = "Male|Female|Other", message = "Gender must be Male, Female, or Other")
	private String gender;

	@Schema(description = "Date of birth of the patient", example = "2002-05-15")
	@NotNull(message = "Date of birth is required")
	@Past(message = "Date of birth must be in the past")
	private LocalDate dateOfBirth;

	@Schema(description = "Patient's 10-digit phone number", example = "9876543210")
	@NotBlank(message = "Phone number is required")
	@Pattern(regexp = "^[0-9]{10}$", message = "Phone number must contain exactly 10 digits")
	private String phone;

	@Schema(description = "Patient's email address", example = "rahul@gmail.com")
	@Email(message = "Please provide a valid email address")
	@Size(max = 100, message = "Email cannot exceed 100 characters")
	private String email;

	@Schema(description = "Patient's residential address", example = "Wardha, Maharashtra")
	@Size(max = 255, message = "Address cannot exceed 255 characters")
	private String address;
}
