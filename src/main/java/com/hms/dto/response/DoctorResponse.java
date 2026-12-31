package com.hms.dto.response;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Response DTO containing doctor details")
public class DoctorResponse {

	@Schema(description = "Unique doctor ID", example = "1")
	private Long id;

	@Schema(description = "Full name of the doctor", example = "Dr. Rahul Sharma")
	private String name;

	@Schema(description = "Doctor's medical speciality", example = "Cardiology")
	private String speciality;

	@Schema(description = "Doctor's phone number", example = "9876543210")
	private String phone;

	@Schema(description = "Doctor's email address", example = "rahul@gmail.com")
	private String email;

	@Schema(description = "Doctor's consultation fee", example = "500.00")
	private BigDecimal consultationFee;

	@Schema(description = "Doctor's total years of experience", example = "10")
	private Integer experience;

	@Schema(description = "Indicates whether the doctor is available", example = "true")
	private Boolean available;
}
