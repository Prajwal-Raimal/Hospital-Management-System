package com.hms.controller;

import static org.mockito.ArgumentMatchers.any;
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

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.hms.dto.request.DoctorRequest;
import com.hms.dto.response.DoctorResponse;
import com.hms.exception.DuplicateResourceException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.service.DoctorService;

@WebMvcTest(DoctorController.class)
class DoctorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DoctorService doctorService;

    private DoctorResponse getDoctorResponse() {

        DoctorResponse response = new DoctorResponse();

        response.setId(1L);
        response.setName("Dr. Amit Sharma");
        response.setSpeciality("Cardiologist");
        response.setPhone("9876543210");
        response.setEmail("amit@gmail.com");
        response.setConsultationFee(new BigDecimal("500.00"));
        response.setExperience(10);
        response.setAvailable(true);

        return response;
    }

    private String getValidDoctorJson() {

        return """
                {
                    "name": "Dr. Amit Sharma",
                    "speciality": "Cardiologist",
                    "phone": "9876543210",
                    "email": "amit@gmail.com",
                    "consultationFee": 500.00,
                    "experience": 10,
                    "available": true
                }
                """;
    }

    // CREATE DOCTOR TESTS

    @Test
    void createDoctor_ShouldReturnCreatedResponse() throws Exception {

        when(doctorService.createDoctor(any(DoctorRequest.class)))
                .thenReturn(getDoctorResponse());

        mockMvc.perform(post("/api/Doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(getValidDoctorJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Dr. Amit Sharma"))
                .andExpect(jsonPath("$.speciality").value("Cardiologist"))
                .andExpect(jsonPath("$.phone").value("9876543210"))
                .andExpect(jsonPath("$.email").value("amit@gmail.com"))
                .andExpect(jsonPath("$.consultationFee").value(500.00))
                .andExpect(jsonPath("$.experience").value(10))
                .andExpect(jsonPath("$.available").value(true));

        verify(doctorService).createDoctor(any(DoctorRequest.class));
    }

    @Test
    void createDoctor_ShouldReturnBadRequest_WhenNameIsMissing()
            throws Exception {

        String json = """
                {
                    "speciality": "Cardiologist",
                    "phone": "9876543210",
                    "email": "amit@gmail.com",
                    "consultationFee": 500.00,
                    "experience": 10,
                    "available": true
                }
                """;

        mockMvc.perform(post("/api/Doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());

        verify(doctorService, never())
                .createDoctor(any(DoctorRequest.class));
    }

    @Test
    void createDoctor_ShouldReturnBadRequest_WhenPhoneIsInvalid()
            throws Exception {

        String json = """
                {
                    "name": "Dr. Amit Sharma",
                    "speciality": "Cardiologist",
                    "phone": "12345",
                    "email": "amit@gmail.com",
                    "consultationFee": 500.00,
                    "experience": 10,
                    "available": true
                }
                """;

        mockMvc.perform(post("/api/Doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());

        verify(doctorService, never())
                .createDoctor(any(DoctorRequest.class));
    }

    @Test
    void createDoctor_ShouldReturnBadRequest_WhenEmailIsInvalid()
            throws Exception {

        String json = """
                {
                    "name": "Dr. Amit Sharma",
                    "speciality": "Cardiologist",
                    "phone": "9876543210",
                    "email": "invalid-email",
                    "consultationFee": 500.00,
                    "experience": 10,
                    "available": true
                }
                """;

        mockMvc.perform(post("/api/Doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());

        verify(doctorService, never())
                .createDoctor(any(DoctorRequest.class));
    }

    @Test
    void createDoctor_ShouldReturnBadRequest_WhenFeeIsInvalid()
            throws Exception {

        String json = """
                {
                    "name": "Dr. Amit Sharma",
                    "speciality": "Cardiologist",
                    "phone": "9876543210",
                    "email": "amit@gmail.com",
                    "consultationFee": 0,
                    "experience": 10,
                    "available": true
                }
                """;

        mockMvc.perform(post("/api/Doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());

        verify(doctorService, never())
                .createDoctor(any(DoctorRequest.class));
    }

    @Test
    void createDoctor_ShouldReturnConflict_WhenDoctorAlreadyExists()
            throws Exception {

        when(doctorService.createDoctor(any(DoctorRequest.class)))
                .thenThrow(new DuplicateResourceException(
                        "Doctor already exists"));

        mockMvc.perform(post("/api/Doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(getValidDoctorJson()))
                .andExpect(status().isConflict());
    }

    // GET ALL DOCTORS TESTS

    @Test
    void getAllDoctors_ShouldReturnDoctorList() throws Exception {

        when(doctorService.getAllDoctors())
                .thenReturn(List.of(getDoctorResponse()));

        mockMvc.perform(get("/api/Doctors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Dr. Amit Sharma"));
    }

    @Test
    void getAllDoctors_ShouldReturnEmptyList() throws Exception {

        when(doctorService.getAllDoctors())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/Doctors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // GET DOCTOR BY ID TESTS

    @Test
    void getDoctorById_ShouldReturnDoctor() throws Exception {

        when(doctorService.getDoctorById(1L))
                .thenReturn(getDoctorResponse());

        mockMvc.perform(get("/api/Doctors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Dr. Amit Sharma"))
                .andExpect(jsonPath("$.speciality").value("Cardiologist"));
    }

    @Test
    void getDoctorById_ShouldReturnNotFound_WhenDoctorDoesNotExist()
            throws Exception {

        when(doctorService.getDoctorById(100L))
                .thenThrow(new ResourceNotFoundException(
                        "Doctor not found with ID: 100"));

        mockMvc.perform(get("/api/Doctors/100"))
                .andExpect(status().isNotFound());
    }

    // UPDATE DOCTOR TESTS

    @Test
    void updateDoctor_ShouldReturnUpdatedDoctor() throws Exception {

        DoctorResponse updatedResponse = getDoctorResponse();
        updatedResponse.setName("Dr. Amit Updated");

        when(doctorService.updateDoctor(
                eq(1L), any(DoctorRequest.class)))
                .thenReturn(updatedResponse);

        mockMvc.perform(put("/api/Doctors/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(getValidDoctorJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Dr. Amit Updated"));

        verify(doctorService)
                .updateDoctor(eq(1L), any(DoctorRequest.class));
    }

    @Test
    void updateDoctor_ShouldReturnNotFound_WhenDoctorDoesNotExist()
            throws Exception {

        when(doctorService.updateDoctor(
                eq(100L), any(DoctorRequest.class)))
                .thenThrow(new ResourceNotFoundException(
                        "Doctor not found with ID: 100"));

        mockMvc.perform(put("/api/Doctors/100")
                .contentType(MediaType.APPLICATION_JSON)
                .content(getValidDoctorJson()))
                .andExpect(status().isNotFound());
    }

    // DELETE DOCTOR TESTS

    @Test
    void deleteDoctor_ShouldReturnNoContent() throws Exception {

        doNothing().when(doctorService).deleteDoctor(1L);

        mockMvc.perform(delete("/api/Doctors/1"))
                .andExpect(status().isNoContent());

        verify(doctorService).deleteDoctor(1L);
    }

    @Test
    void deleteDoctor_ShouldReturnNotFound_WhenDoctorDoesNotExist()
            throws Exception {

        doThrow(new ResourceNotFoundException(
                "Doctor not found with ID: 100"))
                .when(doctorService).deleteDoctor(100L);

        mockMvc.perform(delete("/api/Doctors/100"))
                .andExpect(status().isNotFound());
    }

    // PAGINATION TESTS

    @Test
    void getAllDoctorsByPagination_ShouldReturnSuccess()
            throws Exception {

        mockMvc.perform(get("/api/Doctors/pagination")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk());

        verify(doctorService).getAllDoctorsByPagination(0, 10);
    }

    @Test
    void getAllDoctorsByPagination_ShouldUseDefaultValues()
            throws Exception {

        mockMvc.perform(get("/api/Doctors/pagination"))
                .andExpect(status().isOk());

        verify(doctorService).getAllDoctorsByPagination(0, 10);
    }

    // SORTING TESTS

    @Test
    void getAllDoctorsBySorting_ShouldReturnSortedDoctors()
            throws Exception {

        when(doctorService.getAllDoctorsBySorting("name", "asc"))
                .thenReturn(List.of(getDoctorResponse()));

        mockMvc.perform(get("/api/Doctors/sorting")
                .param("sortBy", "name")
                .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Dr. Amit Sharma"));

        verify(doctorService).getAllDoctorsBySorting("name", "asc");
    }

    @Test
    void getAllDoctorsBySorting_ShouldUseDefaultValues()
            throws Exception {

        when(doctorService.getAllDoctorsBySorting("id", "asc"))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/Doctors/sorting"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(doctorService).getAllDoctorsBySorting("id", "asc");
    }

    // FILTER BY NAME

    @Test
    void getAllDoctorsByName_ShouldReturnDoctors() throws Exception {

        when(doctorService.getAllDoctorsByName("Amit"))
                .thenReturn(List.of(getDoctorResponse()));

        mockMvc.perform(get("/api/Doctors/filter/name")
                .param("name", "Amit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Dr. Amit Sharma"));

        verify(doctorService).getAllDoctorsByName("Amit");
    }

    // FILTER BY SPECIALITY

    @Test
    void getAllDoctorsBySpeciality_ShouldReturnDoctors()
            throws Exception {

        when(doctorService.getAllDoctorsBySpeciality("Cardiologist"))
                .thenReturn(List.of(getDoctorResponse()));

        mockMvc.perform(get("/api/Doctors/filter/speciality")
                .param("speciality", "Cardiologist"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].speciality").value("Cardiologist"));

        verify(doctorService).getAllDoctorsBySpeciality("Cardiologist");
    }

    // FILTER BY PHONE

    @Test
    void getDoctorByPhone_ShouldReturnDoctor() throws Exception {

        when(doctorService.getDoctorByPhone("9876543210"))
                .thenReturn(getDoctorResponse());

        mockMvc.perform(get("/api/Doctors/filter/phone")
                .param("phone", "9876543210"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value("9876543210"));

        verify(doctorService).getDoctorByPhone("9876543210");
    }

    // FILTER BY EMAIL

    @Test
    void getDoctorByEmail_ShouldReturnDoctor() throws Exception {

        when(doctorService.getDoctorByEmail("amit@gmail.com"))
                .thenReturn(getDoctorResponse());

        mockMvc.perform(get("/api/Doctors/filter/email")
                .param("email", "amit@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("amit@gmail.com"));

        verify(doctorService).getDoctorByEmail("amit@gmail.com");
    }

    // FILTER BY CONSULTATION FEE

    @Test
    void getAllDoctorsByConsultationFee_ShouldReturnDoctors()
            throws Exception {

        when(doctorService.getAllDoctorsByConsultationFee(
                new BigDecimal("500")))
                .thenReturn(List.of(getDoctorResponse()));

        mockMvc.perform(get("/api/Doctors/filter/consultationFee")
                .param("consultationFee", "500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].consultationFee").value(500.00));

        verify(doctorService).getAllDoctorsByConsultationFee(
                new BigDecimal("500"));
    }

    // FILTER BY EXPERIENCE

    @Test
    void getAllDoctorsByExperience_ShouldReturnDoctors()
            throws Exception {

        when(doctorService.getAllDoctorsByExperience(10))
                .thenReturn(List.of(getDoctorResponse()));

        mockMvc.perform(get("/api/Doctors/filter/experience")
                .param("experience", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].experience").value(10));

        verify(doctorService).getAllDoctorsByExperience(10);
    }

    // FILTER BY AVAILABILITY

    @Test
    void getAllDoctorsByAvailable_ShouldReturnDoctors()
            throws Exception {

        when(doctorService.getAllDoctorsByAvailable(true))
                .thenReturn(List.of(getDoctorResponse()));

        mockMvc.perform(get("/api/Doctors/filter/available")
                .param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].available").value(true));

        verify(doctorService).getAllDoctorsByAvailable(true);
    }

}
