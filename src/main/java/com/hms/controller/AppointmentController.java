package com.hms.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hms.dto.request.AppointmentRequest;
import com.hms.dto.request.AppointmentStatusRequest;
import com.hms.dto.response.AppointmentResponse;
import com.hms.service.AppointmentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/appointments")
@Validated
@Tag(name = "Appointment Management", description = "APIs for managing hospital appointments")
public class AppointmentController {

	private final AppointmentService appointmentService;

	// Create Appointment
	@PostMapping
	@Operation(summary = "Book Appointment", description = "Book a new appointment for a patient with a doctor")
	@ApiResponse(responseCode = "201", description = "Appointment booked successfully")
	@ApiResponse(responseCode = "400", description = "Invalid appointment details")
	public ResponseEntity<AppointmentResponse> createAppointment(
			@Valid @RequestBody AppointmentRequest appointmentRequest) {

		AppointmentResponse response = appointmentService.createAppointment(appointmentRequest);

		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	// Get All Appointments
	@GetMapping
	@Operation(summary = "Get All Appointments", description = "Retrieve all hospital appointments")
	@ApiResponse(responseCode = "200", description = "Appointments retrieved successfully")
	public ResponseEntity<List<AppointmentResponse>> getAllAppointments() {

		List<AppointmentResponse> response = appointmentService.getAllAppointments();

		return ResponseEntity.ok(response);
	}

	// Get Appointment By ID
	@GetMapping("/{id}")
	@Operation(summary = "Get Appointment By ID", description = "Retrieve appointment using appointment ID")
	@ApiResponse(responseCode = "200", description = "Appointment found successfully")
	@ApiResponse(responseCode = "404", description = "Appointment not found")
	public ResponseEntity<AppointmentResponse> getAppointmentById(
			@Parameter(description = "Appointment ID", example = "1") @PathVariable @Min(1) Long id) {

		AppointmentResponse response = appointmentService.getAppointmentById(id);

		return ResponseEntity.ok(response);
	}

	// Get Appointments By Patient ID
	@GetMapping("/patient/{id}")
	@Operation(summary = "Get Appointments By Patient ID", description = "Retrieve all appointments belonging to a patient")
	@ApiResponse(responseCode = "200", description = "Patient appointments retrieved successfully")
	@ApiResponse(responseCode = "404", description = "Patient not found")
	public ResponseEntity<List<AppointmentResponse>> getAppointmentByPatientId(
			@Parameter(description = "Patient ID", example = "1") @PathVariable @Min(1) Long id) {

		List<AppointmentResponse> response = appointmentService.getAppointmentByPatientId(id);

		return ResponseEntity.ok(response);
	}

	// Get Appointments By Doctor ID
	@GetMapping("/doctor/{id}")
	@Operation(summary = "Get Appointments By Doctor ID", description = "Retrieve all appointments assigned to a doctor")
	@ApiResponse(responseCode = "200", description = "Doctor appointments retrieved successfully")
	@ApiResponse(responseCode = "404", description = "Doctor not found")
	public ResponseEntity<List<AppointmentResponse>> getAppointmentsByDoctorId(
			@Parameter(description = "Doctor ID", example = "1") @PathVariable @Min(1) Long id) {

		List<AppointmentResponse> response = appointmentService.getAppointmentsByDoctorId(id);

		return ResponseEntity.ok(response);
	}

	// Update Appointment
	@PutMapping("/{id}")
	@Operation(summary = "Update Appointment", description = "Update existing appointment details")
	@ApiResponse(responseCode = "200", description = "Appointment updated successfully")
	@ApiResponse(responseCode = "400", description = "Invalid appointment details")
	@ApiResponse(responseCode = "404", description = "Appointment not found")
	public ResponseEntity<AppointmentResponse> updateAppointmentById(
			@Parameter(description = "Appointment ID", example = "1") @PathVariable @Min(1) Long id,
			@Valid @RequestBody AppointmentRequest appointmentRequest) {

		AppointmentResponse response = appointmentService.updateAppointmentById(id, appointmentRequest);

		return ResponseEntity.ok(response);
	}

	// Update Appointment Status
	@PatchMapping("/{id}/status")
	@Operation(summary = "Update Appointment Status", description = "Change the status of an existing appointment")
	@ApiResponse(responseCode = "200", description = "Appointment status updated successfully")
	@ApiResponse(responseCode = "400", description = "Invalid appointment status")
	@ApiResponse(responseCode = "404", description = "Appointment not found")
	public ResponseEntity<AppointmentResponse> updateAppointmentStatus(
			@Parameter(description = "Appointment ID", example = "1") @PathVariable @Min(1) Long id,
			@Valid @RequestBody AppointmentStatusRequest statusRequest) {

		AppointmentResponse response = appointmentService.updateAppointmentStatus(id, statusRequest);

		return ResponseEntity.ok(response);
	}
}
