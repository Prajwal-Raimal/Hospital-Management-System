package com.hms.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hms.dto.request.DoctorRequest;
import com.hms.dto.response.DoctorResponse;
import com.hms.dto.response.PageResponse;
import com.hms.service.DoctorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/doctors")
@Validated
@Tag(name = "Doctor Management", description = "APIs for managing doctors")
public class DoctorController {

	private final DoctorService doctorService;

	// Create Doctor
	@PostMapping
	@Operation(summary = "Create Doctor", description = "Register a new doctor")
	@ApiResponse(responseCode = "201", description = "Doctor created successfully")
	@ApiResponse(responseCode = "400", description = "Invalid doctor details")
	public ResponseEntity<DoctorResponse> createDoctor(@Valid @RequestBody DoctorRequest doctorRequest) {

		DoctorResponse response = doctorService.createDoctor(doctorRequest);

		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	// Get All Doctors
	@GetMapping
	@Operation(summary = "Get All Doctors", description = "Retrieve all doctors")
	@ApiResponse(responseCode = "200", description = "Doctors retrieved successfully")
	public ResponseEntity<List<DoctorResponse>> getAllDoctors() {

		List<DoctorResponse> response = doctorService.getAllDoctors();

		return ResponseEntity.ok(response);
	}

	// Get Doctor By ID
	@GetMapping("/{id}")
	@Operation(summary = "Get Doctor By ID", description = "Retrieve doctor using doctor ID")
	@ApiResponse(responseCode = "200", description = "Doctor found successfully")
	@ApiResponse(responseCode = "404", description = "Doctor not found")
	public ResponseEntity<DoctorResponse> getDoctorById(
			@Parameter(description = "Doctor ID", example = "1") @PathVariable @Min(1) Long id) {

		DoctorResponse response = doctorService.getDoctorById(id);

		return ResponseEntity.ok(response);
	}

	// Update Doctor
	@PutMapping("/{id}")
	@Operation(summary = "Update Doctor", description = "Update existing doctor details")
	@ApiResponse(responseCode = "200", description = "Doctor updated successfully")
	@ApiResponse(responseCode = "400", description = "Invalid doctor details")
	@ApiResponse(responseCode = "404", description = "Doctor not found")
	public ResponseEntity<DoctorResponse> updateDoctorById(
			@Parameter(description = "Doctor ID", example = "1") @PathVariable @Min(1) Long id,
			@Valid @RequestBody DoctorRequest doctorRequest) {

		DoctorResponse response = doctorService.updateDoctor(id, doctorRequest);

		return ResponseEntity.ok(response);
	}

	// Delete Doctor
	@DeleteMapping("/{id}")
	@Operation(summary = "Delete Doctor", description = "Delete doctor using doctor ID")
	@ApiResponse(responseCode = "204", description = "Doctor deleted successfully")
	@ApiResponse(responseCode = "404", description = "Doctor not found")
	public ResponseEntity<Void> deleteDoctorById(
			@Parameter(description = "Doctor ID", example = "1") @PathVariable @Min(1) Long id) {

		doctorService.deleteDoctor(id);

		return ResponseEntity.noContent().build();
	}

	// Pagination
	@GetMapping("/pagination")
	@Operation(summary = "Get Doctors With Pagination", description = "Retrieve doctors page by page")
	@ApiResponse(responseCode = "200", description = "Doctors retrieved successfully")
	public ResponseEntity<PageResponse<DoctorResponse>> getAllDoctorsByPagination(
			@Parameter(description = "Page number starting from 0", example = "0") @RequestParam(defaultValue = "0") @Min(0) int page,

			@Parameter(description = "Number of doctors per page", example = "10") @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

		PageResponse<DoctorResponse> response = doctorService.getAllDoctorsByPagination(page, size);

		return ResponseEntity.ok(response);
	}

	// Sorting
	@GetMapping("/sorting")
	@Operation(summary = "Sort Doctors", description = "Retrieve doctors in ascending or descending order")
	@ApiResponse(responseCode = "200", description = "Doctors sorted successfully")
	public ResponseEntity<List<DoctorResponse>> getAllDoctorsBySorting(
			@Parameter(description = "Field name for sorting", example = "id") @RequestParam(defaultValue = "id") String sortBy,

			@Parameter(description = "Sorting direction: asc or desc", example = "asc") @RequestParam(defaultValue = "asc") String direction) {

		List<DoctorResponse> response = doctorService.getAllDoctorsBySorting(sortBy, direction);

		return ResponseEntity.ok(response);
	}

	// Filter By Name
	@GetMapping("/filter/name")
	@Operation(summary = "Filter Doctors By Name", description = "Find doctors using their name")
	@ApiResponse(responseCode = "200", description = "Doctors retrieved successfully")
	public ResponseEntity<List<DoctorResponse>> getAllDoctorsByName(
			@Parameter(description = "Doctor name", example = "Rahul") @RequestParam String name) {

		List<DoctorResponse> response = doctorService.getAllDoctorsByName(name);

		return ResponseEntity.ok(response);
	}

	// Filter By Speciality
	@GetMapping("/filter/speciality")
	@Operation(summary = "Filter Doctors By Speciality", description = "Find doctors using their speciality")
	@ApiResponse(responseCode = "200", description = "Doctors retrieved successfully")
	public ResponseEntity<List<DoctorResponse>> getAllDoctorsBySpeciality(
			@Parameter(description = "Doctor speciality", example = "Cardiologist") @RequestParam String speciality) {

		List<DoctorResponse> response = doctorService.getAllDoctorsBySpeciality(speciality);

		return ResponseEntity.ok(response);
	}

	// Filter By Phone
	@GetMapping("/filter/phone")
	@Operation(summary = "Filter Doctor By Phone", description = "Find doctor using phone number")
	@ApiResponse(responseCode = "200", description = "Doctor retrieved successfully")
	@ApiResponse(responseCode = "404", description = "Doctor not found")
	public ResponseEntity<DoctorResponse> getDoctorByPhone(
			@Parameter(description = "Doctor phone number", example = "9876543210") @RequestParam String phone) {

		DoctorResponse response = doctorService.getDoctorByPhone(phone);

		return ResponseEntity.ok(response);
	}

	// Filter By Email
	@GetMapping("/filter/email")
	@Operation(summary = "Filter Doctor By Email", description = "Find doctor using email address")
	@ApiResponse(responseCode = "200", description = "Doctor retrieved successfully")
	@ApiResponse(responseCode = "404", description = "Doctor not found")
	public ResponseEntity<DoctorResponse> getDoctorByEmail(
			@Parameter(description = "Doctor email address", example = "doctor@gmail.com") @RequestParam String email) {

		DoctorResponse response = doctorService.getDoctorByEmail(email);

		return ResponseEntity.ok(response);
	}

	// Filter By Consultation Fee
	@GetMapping("/filter/consultationFee")
	@Operation(summary = "Filter Doctors By Consultation Fee", description = "Find doctors using consultation fee")
	@ApiResponse(responseCode = "200", description = "Doctors retrieved successfully")
	public ResponseEntity<List<DoctorResponse>> getAllDoctorsByConsultationFee(
			@Parameter(description = "Doctor consultation fee", example = "500.00") @RequestParam BigDecimal consultationFee) {

		List<DoctorResponse> response = doctorService.getAllDoctorsByConsultationFee(consultationFee);

		return ResponseEntity.ok(response);
	}

	// Filter By Experience
	@GetMapping("/filter/experience")
	@Operation(summary = "Filter Doctors By Experience", description = "Find doctors using years of experience")
	@ApiResponse(responseCode = "200", description = "Doctors retrieved successfully")
	public ResponseEntity<List<DoctorResponse>> getAllDoctorsByExperience(
			@Parameter(description = "Doctor experience in years", example = "5") @RequestParam Integer experience) {

		List<DoctorResponse> response = doctorService.getAllDoctorsByExperience(experience);

		return ResponseEntity.ok(response);
	}

	// Filter By Availability
	@GetMapping("/filter/available")
	@Operation(summary = "Filter Doctors By Availability", description = "Find doctors based on availability")
	@ApiResponse(responseCode = "200", description = "Doctors retrieved successfully")
	public ResponseEntity<List<DoctorResponse>> getAllDoctorsByAvailable(
			@Parameter(description = "Doctor availability", example = "true") @RequestParam Boolean available) {

		List<DoctorResponse> response = doctorService.getAllDoctorsByAvailable(available);

		return ResponseEntity.ok(response);
	}
}
