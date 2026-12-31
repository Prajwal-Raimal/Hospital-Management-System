package com.hms.controller;

import java.time.LocalDate;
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

import com.hms.dto.request.PatientRequest;
import com.hms.dto.response.PageResponse;
import com.hms.dto.response.PatientResponse;
import com.hms.service.PatientService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@Validated
@Tag(name = "Patient Management", description = "APIs for managing patients")
public class PatientController {

	private final PatientService patientService;

	// Create Patient
	@PostMapping
	@Operation(summary = "Create Patient", description = "Register a new patient")
	@ApiResponse(responseCode = "201", description = "Patient created successfully")
	@ApiResponse(responseCode = "400", description = "Invalid patient details")
	public ResponseEntity<PatientResponse> createPatient(@Valid @RequestBody PatientRequest patientRequest) {

		PatientResponse response = patientService.createPatient(patientRequest);

		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	// Get All Patients
	@GetMapping
	@Operation(summary = "Get All Patients", description = "Retrieve all patients")
	@ApiResponse(responseCode = "200", description = "Patients retrieved successfully")
	public ResponseEntity<List<PatientResponse>> getAllPatients() {

		List<PatientResponse> patients = patientService.getAllPatients();

		return ResponseEntity.ok(patients);
	}

	// Get Patient By ID
	@GetMapping("/{id}")
	@Operation(summary = "Get Patient By ID", description = "Retrieve patient using patient ID")
	@ApiResponse(responseCode = "200", description = "Patient found successfully")
	@ApiResponse(responseCode = "404", description = "Patient not found")
	public ResponseEntity<PatientResponse> getPatientById(
			@Parameter(description = "Patient ID", example = "1") @PathVariable @Min(1) Long id) {

		PatientResponse response = patientService.getPatientById(id);

		return ResponseEntity.ok(response);
	}

	// Update Patient
	@PutMapping("/{id}")
	@Operation(summary = "Update Patient", description = "Update existing patient details")
	@ApiResponse(responseCode = "200", description = "Patient updated successfully")
	@ApiResponse(responseCode = "404", description = "Patient not found")
	@ApiResponse(responseCode = "400", description = "Invalid patient details")
	public ResponseEntity<PatientResponse> updatePatientById(
			@Parameter(description = "Patient ID", example = "1") @PathVariable @Min(1) Long id,
			@Valid @RequestBody PatientRequest patientRequest) {

		PatientResponse response = patientService.updatePatientById(id, patientRequest);

		return ResponseEntity.ok(response);
	}

	// Delete Patient
	@DeleteMapping("/{id}")
	@Operation(summary = "Delete Patient", description = "Delete patient using patient ID")
	@ApiResponse(responseCode = "204", description = "Patient deleted successfully")
	@ApiResponse(responseCode = "404", description = "Patient not found")
	public ResponseEntity<Void> deletePatientById(
			@Parameter(description = "Patient ID", example = "1") @PathVariable @Min(1) Long id) {

		patientService.deletePatientById(id);

		return ResponseEntity.noContent().build();
	}

	// Pagination
	@GetMapping("/pagination")
	@Operation(summary = "Get Patients With Pagination", description = "Retrieve patients page by page")
	@ApiResponse(responseCode = "200", description = "Patients retrieved successfully")
	public ResponseEntity<PageResponse<PatientResponse>> getAllPatientsByPagination(
			@Parameter(description = "Page number starting from 0", example = "0") @RequestParam(defaultValue = "0") @Min(0) int page,

			@Parameter(description = "Number of patients per page", example = "10") @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

		PageResponse<PatientResponse> response = patientService.getAllPatientsByPagination(page, size);

		return ResponseEntity.ok(response);
	}

	// Sorting
	@GetMapping("/sorting")
	@Operation(summary = "Sort Patients", description = "Retrieve patients in ascending or descending order")
	@ApiResponse(responseCode = "200", description = "Patients sorted successfully")
	public ResponseEntity<List<PatientResponse>> getAllPatientsBySorting(
			@Parameter(description = "Field name for sorting", example = "id") @RequestParam(defaultValue = "id") String sortBy,

			@Parameter(description = "Sorting direction: asc or desc", example = "asc") @RequestParam(defaultValue = "asc") String direction) {

		List<PatientResponse> response = patientService.getAllPatientsBySorting(sortBy, direction);

		return ResponseEntity.ok(response);
	}

	// Filter By Name
	@GetMapping("/filter/name")
	@Operation(summary = "Filter Patients By Name", description = "Find patients using their name")
	@ApiResponse(responseCode = "200", description = "Patients retrieved successfully")
	public ResponseEntity<List<PatientResponse>> getPatientByName(
			@Parameter(description = "Patient name", example = "Rahul") @RequestParam String name) {

		List<PatientResponse> response = patientService.getPatientByName(name);

		return ResponseEntity.ok(response);
	}

	// Filter By Gender
	@GetMapping("/filter/gender")
	@Operation(summary = "Filter Patients By Gender", description = "Find patients using gender")
	@ApiResponse(responseCode = "200", description = "Patients retrieved successfully")
	public ResponseEntity<List<PatientResponse>> getPatientByGender(
			@Parameter(description = "Patient gender", example = "MALE") @RequestParam String gender) {

		List<PatientResponse> response = patientService.getPatientByGender(gender);

		return ResponseEntity.ok(response);
	}

	// Filter By Date Of Birth
	@GetMapping("/filter/dob")
	@Operation(summary = "Filter Patients By Date Of Birth", description = "Find patients using date of birth")
	@ApiResponse(responseCode = "200", description = "Patients retrieved successfully")
	public ResponseEntity<List<PatientResponse>> getPatientByDob(
			@Parameter(description = "Patient date of birth", example = "2000-05-15") @RequestParam LocalDate dateOfBirth) {

		List<PatientResponse> response = patientService.getPatientByDob(dateOfBirth);

		return ResponseEntity.ok(response);
	}

	// Filter By Phone
	@GetMapping("/filter/phone")
	@Operation(summary = "Filter Patient By Phone", description = "Find a patient using phone number")
	@ApiResponse(responseCode = "200", description = "Patient retrieved successfully")
	@ApiResponse(responseCode = "404", description = "Patient not found")
	public ResponseEntity<PatientResponse> getPatientByPhone(
			@Parameter(description = "Patient phone number", example = "9876543210") @RequestParam String phone) {

		PatientResponse response = patientService.getPatientByPhone(phone);

		return ResponseEntity.ok(response);
	}

	// Filter By Email
	@GetMapping("/filter/email")
	@Operation(summary = "Filter Patient By Email", description = "Find a patient using email")
	@ApiResponse(responseCode = "200", description = "Patient retrieved successfully")
	@ApiResponse(responseCode = "404", description = "Patient not found")
	public ResponseEntity<PatientResponse> getPatientByEmail(
			@Parameter(description = "Patient email address", example = "rahul@gmail.com") @RequestParam String email) {

		PatientResponse response = patientService.getPatientByEmail(email);

		return ResponseEntity.ok(response);
	}

	// Filter By Address
	@GetMapping("/filter/address")
	@Operation(summary = "Filter Patients By Address", description = "Find patients using address")
	@ApiResponse(responseCode = "200", description = "Patients retrieved successfully")
	public ResponseEntity<List<PatientResponse>> getPatientByAddress(
			@Parameter(description = "Patient address", example = "Nagpur") @RequestParam String address) {

		List<PatientResponse> response = patientService.getPatientByAddress(address);

		return ResponseEntity.ok(response);
	}
}
