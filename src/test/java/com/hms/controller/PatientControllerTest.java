package com.hms.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.hms.dto.request.PatientRequest;
import com.hms.dto.response.PatientResponse;
import com.hms.exception.DuplicateResourceException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.service.PatientService;

@WebMvcTest(PatientController.class)
class PatientControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private PatientService patientService;

	private PatientResponse getPatientResponse() {

		PatientResponse response = new PatientResponse();

		response.setId(1L);
		response.setName("Rahul Sharma");
		response.setGender("Male");
		response.setDateOfBirth(LocalDate.of(1998, 5, 10));
		response.setPhone("9876543210");
		response.setEmail("rahul@gmail.com");
		response.setAddress("Nagpur");

		return response;
	}

	private String getValidPatientJson() {

		return """
				{
				    "name": "Rahul Sharma",
				    "gender": "Male",
				    "dateOfBirth": "1998-05-10",
				    "phone": "9876543210",
				    "email": "rahul@gmail.com",
				    "address": "Nagpur"
				}
				""";
	}

	// CREATE PATIENT TESTS

	@Test
	void createPatient_ShouldReturnCreatedResponse() throws Exception {

		when(patientService.createPatient(any(PatientRequest.class))).thenReturn(getPatientResponse());

		mockMvc.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON).content(getValidPatientJson()))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Rahul Sharma")).andExpect(jsonPath("$.gender").value("Male"))
				.andExpect(jsonPath("$.phone").value("9876543210"))
				.andExpect(jsonPath("$.email").value("rahul@gmail.com"));

		verify(patientService).createPatient(any(PatientRequest.class));
	}

	@Test
	void createPatient_ShouldReturnBadRequest_WhenNameIsMissing() throws Exception {

		String json = """
				{
				    "gender": "Male",
				    "dateOfBirth": "1998-05-10",
				    "phone": "9876543210",
				    "email": "rahul@gmail.com"
				}
				""";

		mockMvc.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest());

		verify(patientService, never()).createPatient(any(PatientRequest.class));
	}

	@Test
	void createPatient_ShouldReturnBadRequest_WhenPhoneIsInvalid() throws Exception {

		String json = """
				{
				    "name": "Rahul Sharma",
				    "gender": "Male",
				    "dateOfBirth": "1998-05-10",
				    "phone": "12345",
				    "email": "rahul@gmail.com",
				    "address": "Nagpur"
				}
				""";

		mockMvc.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest());

		verify(patientService, never()).createPatient(any(PatientRequest.class));
	}

	@Test
	void createPatient_ShouldReturnBadRequest_WhenEmailIsInvalid() throws Exception {

		String json = """
				{
				    "name": "Rahul Sharma",
				    "gender": "Male",
				    "dateOfBirth": "1998-05-10",
				    "phone": "9876543210",
				    "email": "invalid-email",
				    "address": "Nagpur"
				}
				""";

		mockMvc.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest());

		verify(patientService, never()).createPatient(any(PatientRequest.class));
	}

	@Test
	void createPatient_ShouldReturnConflict_WhenPhoneAlreadyExists() throws Exception {

		when(patientService.createPatient(any(PatientRequest.class)))
				.thenThrow(new DuplicateResourceException("Patient already exists"));

		mockMvc.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON).content(getValidPatientJson()))
				.andExpect(status().isConflict());
	}

	// GET ALL PATIENTS TESTS

	@Test
	void getAllPatients_ShouldReturnPatientList() throws Exception {

		when(patientService.getAllPatients()).thenReturn(List.of(getPatientResponse()));

		mockMvc.perform(get("/api/patients")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(1)).andExpect(jsonPath("$[0].name").value("Rahul Sharma"));
	}

	@Test
	void getAllPatients_ShouldReturnEmptyList() throws Exception {

		when(patientService.getAllPatients()).thenReturn(List.of());

		mockMvc.perform(get("/api/patients")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
	}

	// GET PATIENT BY ID TESTS

	@Test
	void getPatientById_ShouldReturnPatient() throws Exception {

		when(patientService.getPatientById(1L)).thenReturn(getPatientResponse());

		mockMvc.perform(get("/api/patients/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Rahul Sharma")).andExpect(jsonPath("$.phone").value("9876543210"));
	}

	@Test
	void getPatientById_ShouldReturnNotFound_WhenPatientDoesNotExist() throws Exception {

		when(patientService.getPatientById(100L))
				.thenThrow(new ResourceNotFoundException("Patient not found with ID: 100"));

		mockMvc.perform(get("/api/patients/100")).andExpect(status().isNotFound());
	}

	// UPDATE PATIENT TESTS

	@Test
	void updatePatient_ShouldReturnUpdatedPatient() throws Exception {

		PatientResponse updatedResponse = getPatientResponse();
		updatedResponse.setName("Rahul Updated");

		when(patientService.updatePatientById(eq(1L), any(PatientRequest.class))).thenReturn(updatedResponse);

		mockMvc.perform(put("/api/patients/1").contentType(MediaType.APPLICATION_JSON).content(getValidPatientJson()))
				.andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Rahul Updated"));

		verify(patientService).updatePatientById(eq(1L), any(PatientRequest.class));
	}

	@Test
	void updatePatient_ShouldReturnNotFound_WhenPatientDoesNotExist() throws Exception {

		when(patientService.updatePatientById(eq(100L), any(PatientRequest.class)))
				.thenThrow(new ResourceNotFoundException("Patient not found with ID: 100"));

		mockMvc.perform(put("/api/patients/100").contentType(MediaType.APPLICATION_JSON).content(getValidPatientJson()))
				.andExpect(status().isNotFound());
	}

	// DELETE PATIENT TESTS

	@Test
	void deletePatient_ShouldReturnNoContent() throws Exception {

		doNothing().when(patientService).deletePatientById(1L);

		mockMvc.perform(delete("/api/patients/1")).andExpect(status().isNoContent());

		verify(patientService).deletePatientById(1L);
	}

	@Test
	void deletePatient_ShouldReturnNotFound_WhenPatientDoesNotExist() throws Exception {

		doThrow(new ResourceNotFoundException("Patient not found with ID: 100")).when(patientService)
				.deletePatientById(100L);

		mockMvc.perform(delete("/api/patients/100")).andExpect(status().isNotFound());
	}

	// PAGINATION TESTS

	@Test
	void getAllPatientsByPagination_ShouldReturnSuccess() throws Exception {

		mockMvc.perform(get("/api/patients/pagination").param("page", "0").param("size", "10"))
				.andExpect(status().isOk());

		verify(patientService).getAllPatientsByPagination(0, 10);
	}

	@Test
	void getAllPatientsByPagination_ShouldUseDefaultValues() throws Exception {

		mockMvc.perform(get("/api/patients/pagination")).andExpect(status().isOk());

		verify(patientService).getAllPatientsByPagination(0, 10);
	}

	@Test
	void getAllPatientsByPagination_ShouldRejectNegativePage() throws Exception {

		mockMvc.perform(get("/api/patients/pagination").param("page", "-1").param("size", "10"))
				.andExpect(status().isBadRequest());

		verify(patientService, never()).getAllPatientsByPagination(anyInt(), anyInt());
	}

	@Test
	void getAllPatientsByPagination_ShouldRejectInvalidSize() throws Exception {

		mockMvc.perform(get("/api/patients/pagination").param("page", "0").param("size", "0"))
				.andExpect(status().isBadRequest());

		verify(patientService, never()).getAllPatientsByPagination(anyInt(), anyInt());
	}

	// SORTING TESTS

	@Test
	void getAllPatientsBySorting_ShouldReturnSortedPatients() throws Exception {

		when(patientService.getAllPatientsBySorting("name", "asc")).thenReturn(List.of(getPatientResponse()));

		mockMvc.perform(get("/api/patients/sorting").param("sortBy", "name").param("direction", "asc"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].name").value("Rahul Sharma"));

		verify(patientService).getAllPatientsBySorting("name", "asc");
	}

	@Test
	void getAllPatientsBySorting_ShouldUseDefaultValues() throws Exception {

		when(patientService.getAllPatientsBySorting("id", "asc")).thenReturn(List.of());

		mockMvc.perform(get("/api/patients/sorting")).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(0));

		verify(patientService).getAllPatientsBySorting("id", "asc");
	}

	// FILTER BY NAME

	@Test
	void getPatientByName_ShouldReturnPatients() throws Exception {

		when(patientService.getPatientByName("Rahul")).thenReturn(List.of(getPatientResponse()));

		mockMvc.perform(get("/api/patients/filter/name").param("name", "Rahul")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Rahul Sharma"));

		verify(patientService).getPatientByName("Rahul");
	}

	// FILTER BY GENDER

	@Test
	void getPatientByGender_ShouldReturnPatients() throws Exception {

		when(patientService.getPatientByGender("Male")).thenReturn(List.of(getPatientResponse()));

		mockMvc.perform(get("/api/patients/filter/gender").param("gender", "Male")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].gender").value("Male"));

		verify(patientService).getPatientByGender("Male");
	}

	// FILTER BY DATE OF BIRTH

	@Test
	void getPatientByDob_ShouldReturnPatients() throws Exception {

		when(patientService.getPatientByDob(LocalDate.of(1998, 5, 10))).thenReturn(List.of(getPatientResponse()));

		mockMvc.perform(get("/api/patients/filter/dob").param("dateOfBirth", "1998-05-10")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].dateOfBirth").value("1998-05-10"));

		verify(patientService).getPatientByDob(LocalDate.of(1998, 5, 10));
	}

	// FILTER BY PHONE

	@Test
	void getPatientByPhone_ShouldReturnPatient() throws Exception {

		when(patientService.getPatientByPhone("9876543210")).thenReturn(getPatientResponse());

		mockMvc.perform(get("/api/patients/filter/phone").param("phone", "9876543210")).andExpect(status().isOk())
				.andExpect(jsonPath("$.phone").value("9876543210"));

		verify(patientService).getPatientByPhone("9876543210");
	}

	// FILTER BY EMAIL

	@Test
	void getPatientByEmail_ShouldReturnPatient() throws Exception {

		when(patientService.getPatientByEmail("rahul@gmail.com")).thenReturn(getPatientResponse());

		mockMvc.perform(get("/api/patients/filter/email").param("email", "rahul@gmail.com")).andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("rahul@gmail.com"));

		verify(patientService).getPatientByEmail("rahul@gmail.com");
	}

	// FILTER BY ADDRESS

	@Test
	void getPatientByAddress_ShouldReturnPatients() throws Exception {

		when(patientService.getPatientByAddress("Nagpur")).thenReturn(List.of(getPatientResponse()));

		mockMvc.perform(get("/api/patients/filter/address").param("address", "Nagpur")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].address").value("Nagpur"));

		verify(patientService).getPatientByAddress("Nagpur");
	}

}
