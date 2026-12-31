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

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.hms.dto.request.AppointmentRequest;
import com.hms.dto.request.AppointmentStatusRequest;
import com.hms.dto.response.AppointmentResponse;
import com.hms.enums.AppointmentStatus;
import com.hms.exception.DuplicateResourceException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.service.AppointmentService;

@WebMvcTest(AppointmentController.class)
class AppointmentControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private AppointmentService appointmentService;

	private AppointmentResponse getAppointmentResponse() {

		AppointmentResponse response = new AppointmentResponse();

		response.setId(1L);
		response.setPatientId(1L);
		response.setPatientName("Rahul Sharma");
		response.setDoctorId(2L);
		response.setDoctorName("Dr. Amit Sharma");
		response.setDoctorSpeciality("Cardiologist");
		response.setAppointmentDate(LocalDate.of(2099, 1, 10));
		response.setAppointmentTime(LocalTime.of(10, 30));
		response.setStatus(AppointmentStatus.BOOKED);
		response.setReason("Regular heart checkup");

		return response;
	}

	private String getValidAppointmentJson() {

		return """
				{
				    "patientId": 1,
				    "doctorId": 2,
				    "appointmentDate": "2099-01-10",
				    "appointmentTime": "10:30:00",
				    "reason": "Regular heart checkup"
				}
				""";
	}

	// CREATE APPOINTMENT TESTS

	@Test
	void createAppointment_ShouldReturnCreatedResponse() throws Exception {

		when(appointmentService.createAppointment(any(AppointmentRequest.class))).thenReturn(getAppointmentResponse());

		mockMvc.perform(
				post("/api/appointment").contentType(MediaType.APPLICATION_JSON).content(getValidAppointmentJson()))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.patientId").value(1)).andExpect(jsonPath("$.patientName").value("Rahul Sharma"))
				.andExpect(jsonPath("$.doctorId").value(2)).andExpect(jsonPath("$.doctorName").value("Dr. Amit Sharma"))
				.andExpect(jsonPath("$.status").value("BOOKED"));

		verify(appointmentService).createAppointment(any(AppointmentRequest.class));
	}

	@Test
	void createAppointment_ShouldReturnBadRequest_WhenPatientIdIsMissing() throws Exception {

		String json = """
				{
				    "doctorId": 2,
				    "appointmentDate": "2099-01-10",
				    "appointmentTime": "10:30:00",
				    "reason": "Regular heart checkup"
				}
				""";

		mockMvc.perform(post("/api/appointment").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest());

		verify(appointmentService, never()).createAppointment(any(AppointmentRequest.class));
	}

	@Test
	void createAppointment_ShouldReturnBadRequest_WhenDoctorIdIsMissing() throws Exception {

		String json = """
				{
				    "patientId": 1,
				    "appointmentDate": "2099-01-10",
				    "appointmentTime": "10:30:00",
				    "reason": "Regular heart checkup"
				}
				""";

		mockMvc.perform(post("/api/appointment").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest());

		verify(appointmentService, never()).createAppointment(any(AppointmentRequest.class));
	}

	@Test
	void createAppointment_ShouldReturnBadRequest_WhenReasonIsMissing() throws Exception {

		String json = """
				{
				    "patientId": 1,
				    "doctorId": 2,
				    "appointmentDate": "2099-01-10",
				    "appointmentTime": "10:30:00"
				}
				""";

		mockMvc.perform(post("/api/appointment").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest());

		verify(appointmentService, never()).createAppointment(any(AppointmentRequest.class));
	}

	@Test
	void createAppointment_ShouldReturnConflict_WhenDuplicateAppointment() throws Exception {

		when(appointmentService.createAppointment(any(AppointmentRequest.class)))
				.thenThrow(new DuplicateResourceException("Appointment already exists"));

		mockMvc.perform(
				post("/api/appointment").contentType(MediaType.APPLICATION_JSON).content(getValidAppointmentJson()))
				.andExpect(status().isConflict());
	}

	// GET ALL APPOINTMENTS TESTS

	@Test
	void getAllAppointments_ShouldReturnAppointmentList() throws Exception {

		when(appointmentService.getAllAppointments()).thenReturn(List.of(getAppointmentResponse()));

		mockMvc.perform(get("/api/appointment")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(1)).andExpect(jsonPath("$[0].patientName").value("Rahul Sharma"))
				.andExpect(jsonPath("$[0].doctorName").value("Dr. Amit Sharma"));
	}

	@Test
	void getAllAppointments_ShouldReturnEmptyList() throws Exception {

		when(appointmentService.getAllAppointments()).thenReturn(List.of());

		mockMvc.perform(get("/api/appointment")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
	}

	// GET APPOINTMENT BY ID TESTS

	@Test
	void getAppointmentById_ShouldReturnAppointment() throws Exception {

		when(appointmentService.getAppointmentById(1L)).thenReturn(getAppointmentResponse());

		mockMvc.perform(get("/api/appointment/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.status").value("BOOKED"));
	}

	@Test
	void getAppointmentById_ShouldReturnNotFound_WhenNotExists() throws Exception {

		when(appointmentService.getAppointmentById(100L))
				.thenThrow(new ResourceNotFoundException("Appointment not found with ID: 100"));

		mockMvc.perform(get("/api/appointment/100")).andExpect(status().isNotFound());
	}

	// GET APPOINTMENTS BY PATIENT ID

	@Test
	void getAppointmentByPatientId_ShouldReturnAppointments() throws Exception {

		when(appointmentService.getAppointmentByPatientId(1L)).thenReturn(List.of(getAppointmentResponse()));

		mockMvc.perform(get("/api/appointment/patient/1")).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].patientId").value(1));

		verify(appointmentService).getAppointmentByPatientId(1L);
	}

	@Test
	void getAppointmentByPatientId_ShouldReturnEmptyList() throws Exception {

		when(appointmentService.getAppointmentByPatientId(1L)).thenReturn(List.of());

		mockMvc.perform(get("/api/appointment/patient/1")).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void getAppointmentByPatientId_ShouldReturnNotFound() throws Exception {

		when(appointmentService.getAppointmentByPatientId(100L))
				.thenThrow(new ResourceNotFoundException("Patient not found with ID: 100"));

		mockMvc.perform(get("/api/appointment/patient/100")).andExpect(status().isNotFound());
	}

	// GET APPOINTMENTS BY DOCTOR ID

	@Test
	void getAppointmentsByDoctorId_ShouldReturnAppointments() throws Exception {

		when(appointmentService.getAppointmentsByDoctorId(2L)).thenReturn(List.of(getAppointmentResponse()));

		mockMvc.perform(get("/api/appointment/doctor/2")).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].doctorId").value(2));

		verify(appointmentService).getAppointmentsByDoctorId(2L);
	}

	@Test
	void getAppointmentsByDoctorId_ShouldReturnEmptyList() throws Exception {

		when(appointmentService.getAppointmentsByDoctorId(2L)).thenReturn(List.of());

		mockMvc.perform(get("/api/appointment/doctor/2")).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void getAppointmentsByDoctorId_ShouldReturnNotFound() throws Exception {

		when(appointmentService.getAppointmentsByDoctorId(100L))
				.thenThrow(new ResourceNotFoundException("Doctor not found with ID: 100"));

		mockMvc.perform(get("/api/appointment/doctor/100")).andExpect(status().isNotFound());
	}

	// UPDATE APPOINTMENT TESTS

	@Test
	void updateAppointment_ShouldReturnUpdatedAppointment() throws Exception {

		AppointmentResponse updatedResponse = getAppointmentResponse();
		updatedResponse.setReason("Follow-up consultation");

		when(appointmentService.updateAppointmentById(eq(1L), any(AppointmentRequest.class)))
				.thenReturn(updatedResponse);

		mockMvc.perform(
				put("/api/appointment/1").contentType(MediaType.APPLICATION_JSON).content(getValidAppointmentJson()))
				.andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.reason").value("Follow-up consultation"));

		verify(appointmentService).updateAppointmentById(eq(1L), any(AppointmentRequest.class));
	}

	@Test
	void updateAppointment_ShouldReturnNotFound_WhenNotExists() throws Exception {

		when(appointmentService.updateAppointmentById(eq(100L), any(AppointmentRequest.class)))
				.thenThrow(new ResourceNotFoundException("Appointment not found with ID: 100"));

		mockMvc.perform(
				put("/api/appointment/100").contentType(MediaType.APPLICATION_JSON).content(getValidAppointmentJson()))
				.andExpect(status().isNotFound());
	}

	// UPDATE APPOINTMENT STATUS TESTS

	@Test
	void updateAppointmentStatus_ShouldReturnUpdatedStatus() throws Exception {

		AppointmentResponse response = getAppointmentResponse();
		response.setStatus(AppointmentStatus.CONFIRMED);

		when(appointmentService.updateAppointmentStatus(eq(1L), any(AppointmentStatusRequest.class)))
				.thenReturn(response);

		String json = """
				{
				    "status": "CONFIRMED"
				}
				""";

		mockMvc.perform(patch("/api/appointment/1/status").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CONFIRMED"));

		verify(appointmentService).updateAppointmentStatus(eq(1L), any(AppointmentStatusRequest.class));
	}

	@Test
	void updateAppointmentStatus_ShouldReturnBadRequest_WhenStatusIsMissing() throws Exception {

		String json = """
				{
				}
				""";

		mockMvc.perform(patch("/api/appointment/1/status").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest());

		verify(appointmentService, never()).updateAppointmentStatus(anyLong(), any(AppointmentStatusRequest.class));
	}

	@Test
	void updateAppointmentStatus_ShouldReturnNotFound_WhenAppointmentNotExists() throws Exception {

		String json = """
				{
				    "status": "CONFIRMED"
				}
				""";

		when(appointmentService.updateAppointmentStatus(eq(100L), any(AppointmentStatusRequest.class)))
				.thenThrow(new ResourceNotFoundException("Appointment not found with ID: 100"));

		mockMvc.perform(patch("/api/appointment/100/status").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isNotFound());
	}

	@Test
	void updateAppointmentStatus_ShouldReturnBadRequest_WhenTransitionIsInvalid() throws Exception {

		String json = """
				{
				    "status": "COMPLETED"
				}
				""";

		when(appointmentService.updateAppointmentStatus(eq(1L), any(AppointmentStatusRequest.class)))
				.thenThrow(new IllegalArgumentException("Invalid appointment status transition"));

		mockMvc.perform(patch("/api/appointment/1/status").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest());
	}

}
