
package com.hms.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HospitalManagementSystemIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	// COMPLETE PATIENT WORKFLOW

	@Test
	void patientWorkflow_ShouldCreateGetUpdateAndDeletePatient() throws Exception {

		String patientJson = """
				{
				    "name": "Rahul Sharma",
				    "gender": "Male",
				    "dateOfBirth": "2000-05-15",
				    "phone": "9876543210",
				    "email": "rahul@example.com",
				    "address": "Wardha"
				}
				""";

		// CREATE PATIENT

		String response = mockMvc
				.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON).content(patientJson))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Rahul Sharma")).andReturn()
				.getResponse().getContentAsString();

		Long patientId = com.jayway.jsonpath.JsonPath.parse(response).read("$.id", Long.class);

		// GET PATIENT

		mockMvc.perform(get("/api/patients/" + patientId)).andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(patientId)).andExpect(jsonPath("$.name").value("Rahul Sharma"));

		// UPDATE PATIENT

		String updatedPatientJson = """
				{
				    "name": "Rahul Updated",
				    "gender": "Male",
				    "dateOfBirth": "2000-05-15",
				    "phone": "9876543210",
				    "email": "rahul@example.com",
				    "address": "Nagpur"
				}
				""";

		mockMvc.perform(
				put("/api/patients/" + patientId).contentType(MediaType.APPLICATION_JSON).content(updatedPatientJson))
				.andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Rahul Updated"))
				.andExpect(jsonPath("$.address").value("Nagpur"));

		// DELETE PATIENT

		mockMvc.perform(delete("/api/patients/" + patientId)).andExpect(status().isNoContent());

		// VERIFY DELETION

		mockMvc.perform(get("/api/patients/" + patientId)).andExpect(status().isNotFound());
	}

	// COMPLETE DOCTOR WORKFLOW

	@Test
	void doctorWorkflow_ShouldCreateGetUpdateAndDeleteDoctor() throws Exception {

		String doctorJson = """
				{
				    "name": "Dr. Amit Sharma",
				    "speciality": "Cardiology",
				    "phone": "9876543211",
				    "email": "amit@example.com",
				    "consultationFee": 1000.00,
				    "experience": 10,
				    "available": true
				}
				""";

		// CREATE DOCTOR

		String response = mockMvc
				.perform(post("/api/Doctors").contentType(MediaType.APPLICATION_JSON).content(doctorJson))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Dr. Amit Sharma")).andReturn()
				.getResponse().getContentAsString();

		Long doctorId = com.jayway.jsonpath.JsonPath.parse(response).read("$.id", Long.class);

		// GET DOCTOR

		mockMvc.perform(get("/api/Doctors/" + doctorId)).andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(doctorId));

		// UPDATE DOCTOR

		String updatedDoctorJson = """
				{
				    "name": "Dr. Amit Updated",
				    "speciality": "Cardiology",
				    "phone": "9876543211",
				    "email": "amit@example.com",
				    "consultationFee": 1500.00,
				    "experience": 12,
				    "available": true
				}
				""";

		mockMvc.perform(
				put("/api/Doctors/" + doctorId).contentType(MediaType.APPLICATION_JSON).content(updatedDoctorJson))
				.andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Dr. Amit Updated"))
				.andExpect(jsonPath("$.consultationFee").value(1500.00));

		// DELETE DOCTOR

		mockMvc.perform(delete("/api/Doctors/" + doctorId)).andExpect(status().isNoContent());

		// VERIFY DELETION

		mockMvc.perform(get("/api/Doctors/" + doctorId)).andExpect(status().isNotFound());
	}

	// COMPLETE APPOINTMENT WORKFLOW

	@Test
	void appointmentWorkflow_ShouldCreateGetAndUpdateStatus() throws Exception {

		// CREATE PATIENT

		String patientJson = """
				{
				    "name": "Appointment Patient",
				    "gender": "Male",
				    "dateOfBirth": "2000-05-15",
				    "phone": "9876543212",
				    "email": "appointment.patient@example.com",
				    "address": "Wardha"
				}
				""";

		String patientResponse = mockMvc
				.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON).content(patientJson))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();

		Long patientId = com.jayway.jsonpath.JsonPath.parse(patientResponse).read("$.id", Long.class);

		// CREATE DOCTOR

		String doctorJson = """
				{
				    "name": "Dr. Appointment",
				    "speciality": "Cardiology",
				    "phone": "9876543213",
				    "email": "appointment.doctor@example.com",
				    "consultationFee": 1200.00,
				    "experience": 8,
				    "available": true
				}
				""";

		String doctorResponse = mockMvc
				.perform(post("/api/Doctors").contentType(MediaType.APPLICATION_JSON).content(doctorJson))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();

		Long doctorId = com.jayway.jsonpath.JsonPath.parse(doctorResponse).read("$.id", Long.class);

		// CREATE APPOINTMENT

		String appointmentJson = """
				{
				    "patientId": %d,
				    "doctorId": %d,
				    "appointmentDate": "2099-01-10",
				    "appointmentTime": "10:30:00",
				    "reason": "Regular health checkup"
				}
				""".formatted(patientId, doctorId);

		String appointmentResponse = mockMvc
				.perform(post("/api/appointment").contentType(MediaType.APPLICATION_JSON).content(appointmentJson))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("BOOKED")).andReturn()
				.getResponse().getContentAsString();

		Long appointmentId = com.jayway.jsonpath.JsonPath.parse(appointmentResponse).read("$.id", Long.class);

		// GET APPOINTMENT

		mockMvc.perform(get("/api/appointment/" + appointmentId)).andExpect(status().isOk())
				.andExpect(jsonPath("$.patientId").value(patientId)).andExpect(jsonPath("$.doctorId").value(doctorId));

		// UPDATE APPOINTMENT STATUS

		String statusJson = """
				{
				    "status": "CONFIRMED"
				}
				""";

		mockMvc.perform(patch("/api/appointment/" + appointmentId + "/status").contentType(MediaType.APPLICATION_JSON)
				.content(statusJson)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CONFIRMED"));
	}

	// COMPLETE BILL WORKFLOW

	@Test
	void billWorkflow_ShouldCreateGetUpdateAndChangePaymentStatus() throws Exception {

		// CREATE PATIENT

		String patientJson = """
				{
				    "name": "Bill Patient",
				    "gender": "Male",
				    "dateOfBirth": "2000-05-15",
				    "phone": "9876543214",
				    "email": "bill.patient@example.com",
				    "address": "Wardha"
				}
				""";

		String patientResponse = mockMvc
				.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON).content(patientJson))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();

		Long patientId = com.jayway.jsonpath.JsonPath.parse(patientResponse).read("$.id", Long.class);

		// CREATE DOCTOR

		String doctorJson = """
				{
				    "name": "Dr. Bill",
				    "speciality": "General Medicine",
				    "phone": "9876543215",
				    "email": "bill.doctor@example.com",
				    "consultationFee": 1500.00,
				    "experience": 10,
				    "available": true
				}
				""";

		String doctorResponse = mockMvc
				.perform(post("/api/Doctors").contentType(MediaType.APPLICATION_JSON).content(doctorJson))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();

		Long doctorId = com.jayway.jsonpath.JsonPath.parse(doctorResponse).read("$.id", Long.class);

		// CREATE APPOINTMENT

		String appointmentJson = """
				{
				    "patientId": %d,
				    "doctorId": %d,
				    "appointmentDate": "2099-02-10",
				    "appointmentTime": "11:30:00",
				    "reason": "Bill workflow checkup"
				}
				""".formatted(patientId, doctorId);

		String appointmentResponse = mockMvc
				.perform(post("/api/appointment").contentType(MediaType.APPLICATION_JSON).content(appointmentJson))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();

		Long appointmentId = com.jayway.jsonpath.JsonPath.parse(appointmentResponse).read("$.id", Long.class);

		// CREATE BILL

		String billJson = """
				{
				    "patientId": %d,
				    "appointmentId": %d,
				    "amount": 1500.00,
				    "paymentMethod": "UPI"
				}
				""".formatted(patientId, appointmentId);

		String billResponse = mockMvc
				.perform(post("/api/bills").contentType(MediaType.APPLICATION_JSON).content(billJson))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("PENDING"))
				.andExpect(jsonPath("$.amount").value(1500.00)).andReturn().getResponse().getContentAsString();

		Long billId = com.jayway.jsonpath.JsonPath.parse(billResponse).read("$.id", Long.class);

		// GET BILL

		mockMvc.perform(get("/api/bills/" + billId)).andExpect(status().isOk())
				.andExpect(jsonPath("$.patientId").value(patientId))
				.andExpect(jsonPath("$.appointmentId").value(appointmentId));

		// UPDATE BILL

		String updatedBillJson = """
				{
				    "amount": 2000.00,
				    "paymentMethod": "CARD"
				}
				""";

		mockMvc.perform(put("/api/bills/" + billId).contentType(MediaType.APPLICATION_JSON).content(updatedBillJson))
				.andExpect(status().isOk()).andExpect(jsonPath("$.amount").value(2000.00))
				.andExpect(jsonPath("$.paymentMethod").value("CARD"));

		// UPDATE PAYMENT STATUS

		String paymentStatusJson = """
				{
				    "status": "PAID"
				}
				""";

		mockMvc.perform(patch("/api/bills/" + billId + "/status").contentType(MediaType.APPLICATION_JSON)
				.content(paymentStatusJson)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PAID"));
	}
}
