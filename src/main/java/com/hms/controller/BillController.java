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

import com.hms.dto.request.BillRequest;
import com.hms.dto.request.BillUpdateRequest;
import com.hms.dto.request.PaymentStatusRequest;
import com.hms.dto.response.BillResponse;
import com.hms.service.BillService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/bills")
@Validated
@Tag(name = "Bill Management", description = "APIs for managing hospital bills and payments")
public class BillController {

	private final BillService billService;

	// Create Bill
	@PostMapping
	@Operation(summary = "Create Bill", description = "Generate a new bill for an appointment")
	@ApiResponse(responseCode = "201", description = "Bill created successfully")
	@ApiResponse(responseCode = "400", description = "Invalid bill details")
	public ResponseEntity<BillResponse> createBill(@Valid @RequestBody BillRequest billRequest) {

		BillResponse response = billService.createBill(billRequest);

		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	// Get All Bills
	@GetMapping
	@Operation(summary = "Get All Bills", description = "Retrieve all hospital bills")
	@ApiResponse(responseCode = "200", description = "Bills retrieved successfully")
	public ResponseEntity<List<BillResponse>> getAllBills() {

		List<BillResponse> response = billService.getAllBills();

		return ResponseEntity.ok(response);
	}

	// Get Bill By ID
	@GetMapping("/{id}")
	@Operation(summary = "Get Bill By ID", description = "Retrieve bill using bill ID")
	@ApiResponse(responseCode = "200", description = "Bill found successfully")
	@ApiResponse(responseCode = "404", description = "Bill not found")
	public ResponseEntity<BillResponse> getBillById(
			@Parameter(description = "Bill ID", example = "1") @PathVariable @Min(1) Long id) {

		BillResponse response = billService.getBillById(id);

		return ResponseEntity.ok(response);
	}

	// Get Bills By Patient ID
	@GetMapping("/patient/{id}")
	@Operation(summary = "Get Bills By Patient ID", description = "Retrieve all bills belonging to a patient")
	@ApiResponse(responseCode = "200", description = "Patient bills retrieved successfully")
	@ApiResponse(responseCode = "404", description = "Patient not found")
	public ResponseEntity<List<BillResponse>> getAllBillsByPatientId(
			@Parameter(description = "Patient ID", example = "1") @PathVariable @Min(1) Long id) {

		List<BillResponse> response = billService.getAllBillsByPatientId(id);

		return ResponseEntity.ok(response);
	}

	// Get Bill By Appointment ID
	@GetMapping("/appointment/{id}")
	@Operation(summary = "Get Bill By Appointment ID", description = "Retrieve the bill associated with an appointment")
	@ApiResponse(responseCode = "200", description = "Appointment bill retrieved successfully")
	@ApiResponse(responseCode = "404", description = "Bill or appointment not found")
	public ResponseEntity<BillResponse> getBillByAppointmentId(
			@Parameter(description = "Appointment ID", example = "1") @PathVariable @Min(1) Long id) {

		BillResponse response = billService.getBillByAppointmentId(id);

		return ResponseEntity.ok(response);
	}

	// Update Bill
	@PutMapping("/{id}")
	@Operation(summary = "Update Bill", description = "Update existing bill details")
	@ApiResponse(responseCode = "200", description = "Bill updated successfully")
	@ApiResponse(responseCode = "400", description = "Invalid bill details")
	@ApiResponse(responseCode = "404", description = "Bill not found")
	public ResponseEntity<BillResponse> updateBill(
			@Parameter(description = "Bill ID", example = "1") @PathVariable @Min(1) Long id,
			@Valid @RequestBody BillUpdateRequest billUpdateRequest) {

		BillResponse response = billService.updateBill(id, billUpdateRequest);

		return ResponseEntity.ok(response);
	}

	// Update Bill Payment Status
	@PatchMapping("/{id}/status")
	@Operation(summary = "Update Bill Payment Status", description = "Update payment status of an existing bill")
	@ApiResponse(responseCode = "200", description = "Payment status updated successfully")
	@ApiResponse(responseCode = "400", description = "Invalid payment status")
	@ApiResponse(responseCode = "404", description = "Bill not found")
	public ResponseEntity<BillResponse> updateBillStatus(
			@Parameter(description = "Bill ID", example = "1") @PathVariable @Min(1) Long id,
			@Valid @RequestBody PaymentStatusRequest paymentStatusRequest) {

		BillResponse response = billService.updateBillStatus(id, paymentStatusRequest);

		return ResponseEntity.ok(response);
	}
}
