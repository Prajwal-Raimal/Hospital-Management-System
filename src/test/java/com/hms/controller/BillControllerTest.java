package com.hms.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.hms.dto.request.BillRequest;
import com.hms.dto.request.BillUpdateRequest;
import com.hms.dto.request.PaymentStatusRequest;
import com.hms.dto.response.BillResponse;
import com.hms.enums.PaymentMethod;
import com.hms.enums.PaymentStatus;
import com.hms.exception.DuplicateResourceException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.service.BillService;

@WebMvcTest(BillController.class)
class BillControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private BillService billService;

	// HELPER METHODS

	private BillResponse getBillResponse() {

		BillResponse response = new BillResponse();

		response.setId(1L);
		response.setPatientId(1L);
		response.setPatientName("Rahul Sharma");
		response.setAppointmentId(10L);
		response.setAmount(new BigDecimal("1500.00"));
		response.setBillDate(LocalDate.of(2026, 12, 30));
		response.setStatus(PaymentStatus.PENDING);
		response.setPaymentMethod(PaymentMethod.UPI);

		return response;
	}

	private String getValidBillJson() {

		return """
				{
				    "patientId": 1,
				    "appointmentId": 10,
				    "amount": 1500.00,
				    "paymentMethod": "UPI"
				}
				""";
	}

	// CREATE BILL TESTS

	@Test
	void createBill_ShouldReturnCreatedResponse() throws Exception {

		when(billService.createBill(any(BillRequest.class))).thenReturn(getBillResponse());

		mockMvc.perform(post("/api/bills").contentType(MediaType.APPLICATION_JSON).content(getValidBillJson()))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.patientId").value(1)).andExpect(jsonPath("$.patientName").value("Rahul Sharma"))
				.andExpect(jsonPath("$.appointmentId").value(10)).andExpect(jsonPath("$.amount").value(1500.00))
				.andExpect(jsonPath("$.status").value("PENDING")).andExpect(jsonPath("$.paymentMethod").value("UPI"));

		verify(billService).createBill(any(BillRequest.class));
	}

	@Test
	void createBill_ShouldReturnBadRequest_WhenPatientIdIsMissing() throws Exception {

		String json = """
				{
				    "appointmentId": 10,
				    "amount": 1500.00,
				    "paymentMethod": "UPI"
				}
				""";

		mockMvc.perform(post("/api/bills").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest());

		verify(billService, never()).createBill(any(BillRequest.class));
	}

	@Test
	void createBill_ShouldReturnBadRequest_WhenAmountIsInvalid() throws Exception {

		String json = """
				{
				    "patientId": 1,
				    "appointmentId": 10,
				    "amount": 0,
				    "paymentMethod": "UPI"
				}
				""";

		mockMvc.perform(post("/api/bills").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest());

		verify(billService, never()).createBill(any(BillRequest.class));
	}

	@Test
	void createBill_ShouldReturnConflict_WhenBillAlreadyExists() throws Exception {

		when(billService.createBill(any(BillRequest.class)))
				.thenThrow(new DuplicateResourceException("Bill already exists"));

		mockMvc.perform(post("/api/bills").contentType(MediaType.APPLICATION_JSON).content(getValidBillJson()))
				.andExpect(status().isConflict());
	}

	@Test
	void createBill_ShouldReturnBadRequest_WhenAppointmentBelongsToAnotherPatient() throws Exception {

		when(billService.createBill(any(BillRequest.class)))
				.thenThrow(new IllegalArgumentException("This appointment does not belong to the given patient"));

		mockMvc.perform(post("/api/bills").contentType(MediaType.APPLICATION_JSON).content(getValidBillJson()))
				.andExpect(status().isBadRequest());

		verify(billService).createBill(any(BillRequest.class));
	}

	// GET ALL BILLS TESTS

	@Test
	void getAllBills_ShouldReturnBillList() throws Exception {

		when(billService.getAllBills()).thenReturn(List.of(getBillResponse()));

		mockMvc.perform(get("/api/bills")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(1)).andExpect(jsonPath("$[0].patientName").value("Rahul Sharma"));
	}

	@Test
	void getAllBills_ShouldReturnEmptyList() throws Exception {

		when(billService.getAllBills()).thenReturn(List.of());

		mockMvc.perform(get("/api/bills")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
	}

	// GET BILL BY ID TESTS

	@Test
	void getBillById_ShouldReturnBill() throws Exception {

		when(billService.getBillById(1L)).thenReturn(getBillResponse());

		mockMvc.perform(get("/api/bills/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.amount").value(1500.00)).andExpect(jsonPath("$.status").value("PENDING"));
	}

	@Test
	void getBillById_ShouldReturnNotFound_WhenBillDoesNotExist() throws Exception {

		when(billService.getBillById(100L)).thenThrow(new ResourceNotFoundException("Bill not found with ID: 100"));

		mockMvc.perform(get("/api/bills/100")).andExpect(status().isNotFound());
	}

	// GET BILLS BY PATIENT ID TESTS

	@Test
	void getAllBillsByPatientId_ShouldReturnBills() throws Exception {

		when(billService.getAllBillsByPatientId(1L)).thenReturn(List.of(getBillResponse()));

		mockMvc.perform(get("/api/bills/patient/1")).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].patientId").value(1));

		verify(billService).getAllBillsByPatientId(1L);
	}

	@Test
	void getAllBillsByPatientId_ShouldReturnEmptyList() throws Exception {

		when(billService.getAllBillsByPatientId(1L)).thenReturn(List.of());

		mockMvc.perform(get("/api/bills/patient/1")).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void getAllBillsByPatientId_ShouldReturnNotFound() throws Exception {

		when(billService.getAllBillsByPatientId(100L))
				.thenThrow(new ResourceNotFoundException("Patient not found with ID: 100"));

		mockMvc.perform(get("/api/bills/patient/100")).andExpect(status().isNotFound());
	}

	// GET BILL BY APPOINTMENT ID TESTS

	@Test
	void getBillByAppointmentId_ShouldReturnBill() throws Exception {

		when(billService.getBillByAppointmentId(10L)).thenReturn(getBillResponse());

		mockMvc.perform(get("/api/bills/appointment/10")).andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1)).andExpect(jsonPath("$.appointmentId").value(10));

		verify(billService).getBillByAppointmentId(10L);
	}

	@Test
	void getBillByAppointmentId_ShouldReturnNotFound() throws Exception {

		when(billService.getBillByAppointmentId(100L))
				.thenThrow(new ResourceNotFoundException("Bill not found for appointment ID: 100"));

		mockMvc.perform(get("/api/bills/appointment/100")).andExpect(status().isNotFound());
	}

	// UPDATE BILL TESTS

	@Test
	void updateBill_ShouldReturnUpdatedBill() throws Exception {

		BillResponse updatedResponse = getBillResponse();
		updatedResponse.setAmount(new BigDecimal("2000.00"));
		updatedResponse.setPaymentMethod(PaymentMethod.CARD);

		when(billService.updateBill(eq(1L), any(BillUpdateRequest.class))).thenReturn(updatedResponse);

		String json = """
				{
				    "amount": 2000.00,
				    "paymentMethod": "CARD"
				}
				""";

		mockMvc.perform(put("/api/bills/1").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isOk()).andExpect(jsonPath("$.amount").value(2000.00))
				.andExpect(jsonPath("$.paymentMethod").value("CARD"));

		verify(billService).updateBill(eq(1L), any(BillUpdateRequest.class));
	}

	@Test
	void updateBill_ShouldReturnNotFound_WhenBillDoesNotExist() throws Exception {

		when(billService.updateBill(eq(100L), any(BillUpdateRequest.class)))
				.thenThrow(new ResourceNotFoundException("Bill not found with ID: 100"));

		String json = """
				{
				    "amount": 2000.00,
				    "paymentMethod": "CARD"
				}
				""";

		mockMvc.perform(put("/api/bills/100").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isNotFound());
	}

	@Test
	void updateBill_ShouldReturnBadRequest_WhenAmountIsInvalid() throws Exception {

		String json = """
				{
				    "amount": 0,
				    "paymentMethod": "CARD"
				}
				""";

		mockMvc.perform(put("/api/bills/1").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest());

		verify(billService, never()).updateBill(eq(1L), any(BillUpdateRequest.class));
	}

	// UPDATE PAYMENT STATUS TESTS

	@Test
	void updateBillStatus_ShouldReturnUpdatedStatus() throws Exception {

		BillResponse updatedResponse = getBillResponse();
		updatedResponse.setStatus(PaymentStatus.PAID);

		when(billService.updateBillStatus(eq(1L), any(PaymentStatusRequest.class))).thenReturn(updatedResponse);

		String json = """
				{
				    "status": "PAID"
				}
				""";

		mockMvc.perform(patch("/api/bills/1/status").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PAID"));

		verify(billService).updateBillStatus(eq(1L), any(PaymentStatusRequest.class));
	}

	@Test
	void updateBillStatus_ShouldReturnBadRequest_WhenStatusIsMissing() throws Exception {

		String json = """
				{
				}
				""";

		mockMvc.perform(patch("/api/bills/1/status").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest());

		verify(billService, never()).updateBillStatus(anyLong(), any(PaymentStatusRequest.class));
	}

	@Test
	void updateBillStatus_ShouldReturnNotFound_WhenBillDoesNotExist() throws Exception {

		String json = """
				{
				    "status": "PAID"
				}
				""";

		when(billService.updateBillStatus(eq(100L), any(PaymentStatusRequest.class)))
				.thenThrow(new ResourceNotFoundException("Bill not found with ID: 100"));

		mockMvc.perform(patch("/api/bills/100/status").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isNotFound());
	}

	@Test
	void updateBillStatus_ShouldReturnBadRequest_WhenTransitionIsInvalid() throws Exception {

		String json = """
				{
				    "status": "REFUNDED"
				}
				""";

		when(billService.updateBillStatus(eq(1L), any(PaymentStatusRequest.class)))
				.thenThrow(new IllegalArgumentException("Invalid payment status transition"));

		mockMvc.perform(patch("/api/bills/1/status").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest());

		verify(billService).updateBillStatus(eq(1L), any(PaymentStatusRequest.class));
	}

}
