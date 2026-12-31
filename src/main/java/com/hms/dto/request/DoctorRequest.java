package com.hms.dto.request;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Request DTO for creating or updating doctor details")
public class DoctorRequest {

	@Schema(description = "Full name of the doctor", example = "Dr. Rahul Sharma")
	@NotBlank(message = "Doctor name is required")
	@Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters")
	private String name;

	@Schema(description = "Doctor's medical speciality", example = "Cardiology")
	@NotBlank(message = "Speciality is required")
	@Size(min = 2, max = 100, message = "Speciality must be between 2 and 100 characters")
	private String speciality;

	@Schema(description = "Doctor's 10-digit phone number", example = "9876543210")
	@NotBlank(message = "Phone number is required")
	@Pattern(regexp = "^[0-9]{10}$", message = "Phone number must contain exactly 10 digits")
	private String phone;

	@Schema(description = "Doctor's email address", example = "rahul@gmail.com")
	@NotBlank(message = "Email is required")
	@Email(message = "Please provide a valid email address")
	@Size(max = 100, message = "Email cannot exceed 100 characters")
	private String email;

	@Schema(description = "Doctor's consultation fee", example = "500.00")
	@NotNull(message = "Consultation fee is required")
	@DecimalMin(value = "0.0", inclusive = false, message = "Consultation fee must be greater than zero")
	private BigDecimal consultationFee;

	@Schema(description = "Doctor's total years of experience", example = "10")
	@NotNull(message = "Experience is required")
	@PositiveOrZero(message = "Experience cannot be negative")
	@Max(value = 60, message = "Experience cannot exceed 60 years")
	private Integer experience;

	@Schema(description = "Indicates whether the doctor is currently available", example = "true")
	@NotNull(message = "Availability status is required")
	private Boolean available;
}
